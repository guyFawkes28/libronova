package com.libronova;

import com.libronova.config.AppConfig;
import com.libronova.config.DBConnection;
import com.libronova.controller.BookController;
import com.libronova.controller.LoanController;
import com.libronova.controller.MemberController;
import com.libronova.controller.UserController;
import com.libronova.dao.jdbc.JdbcLoanDao;
import com.libronova.dao.jdbc.JdbcMemberDao;
import com.libronova.dao.jdbc.JdbcBookDao;
import com.libronova.dao.jdbc.JdbcUserDao;
import com.libronova.model.Book;
import com.libronova.model.Loan;
import com.libronova.model.Member;
import com.libronova.model.Role;
import com.libronova.model.User;
import com.libronova.service.*;
import com.libronova.util.AppLogger;
import com.libronova.util.TablePrinter;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;

public class AppMain {
    public static void main(String[] args) {
        try {
            AppConfig config = new AppConfig();
            DBConnection db = new DBConnection(config);
            BookController bookController = new BookController(new BookService(new JdbcBookDao(db)));
            UserService userService = new UserCreateDefaultsDecorator(new UserServiceImpl(new JdbcUserDao(db)));
            UserController userController = new UserController(userService);
            MemberController memberController = new MemberController(new MemberService(new JdbcMemberDao(db)));
            LoanController loanController = new LoanController(new LoanService(
                    db, new JdbcBookDao(db), new JdbcMemberDao(db), new JdbcLoanDao(db), config
            ));
            ExportService exportService = new ExportService();
            ensureDefaultUsers(userController);
            loginAndMenu(userController, bookController, memberController, loanController, exportService);
        } catch (Exception e) {
            AppLogger.get().log(Level.SEVERE, "Fallo inicial", e);
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void loginAndMenu(UserController userController, BookController bookController, MemberController memberController, LoanController loanController, ExportService exportService) throws Exception {
        User user;
        while (true) {
            String username = promptRequiredString("Usuario");
            if (username == null) return;
            String password = promptRequiredPassword("Password");
            if (password == null) return;
            try {
                user = userController.login(username, password);
                break;
            } catch (Exception e) {
                AppLogger.get().log(Level.WARNING, "Login inválido", e);
                JOptionPane.showMessageDialog(null, "Login inválido: " + e.getMessage(), "Autenticación", JOptionPane.WARNING_MESSAGE);
            }
        }
        JOptionPane.showMessageDialog(null, "Bienvenido " + user.getUsername() + " (" + user.getRole() + ")");
        boolean admin = isAdmin(user);
        while (true) {
            String menu = admin
                    ? "MENU PRINCIPAL (ADMIN)\n1.Catalogo\n2.Socios\n3.Usuarios\n4.Prestamos\n5.Exportaciones\n0.Salir"
                    : "MENU PRINCIPAL (ASISTENTE)\n1.Catalogo (consulta)\n2.Socios (consulta)\n4.Prestamos\n5.Exportaciones\n0.Salir";
            String op = JOptionPane.showInputDialog(menu);
            if (op == null) {
                int confirm = JOptionPane.showConfirmDialog(null, "¿Salir del sistema?", "Confirmar salida", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) break;
                continue;
            }
            if ("0".equals(op)) break;
            try {
                switch (op) {
                    case "1" -> menuCatalogo(bookController, user);
                    case "2" -> menuSocios(memberController, user);
                    case "3" -> {
                        requireAdmin(user);
                        menuUsuarios(userController);
                    }
                    case "4" -> menuPrestamos(loanController);
                    case "5" -> {
                        exportService.exportBooks(bookController.list(), "libros_export.csv");
                        List<Loan> vencidos = loanController.vencidos();
                        exportService.exportOverdues(vencidos, "prestamos_vencidos.csv");
                        exportService.exportMembers(memberController.list(), "socios.csv");
                        JOptionPane.showMessageDialog(null, "Exportados: libros_export.csv, prestamos_vencidos.csv y socios.csv");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> JOptionPane.showMessageDialog(null, "Opción inválida");
                }
            } catch (Exception e) {
                AppLogger.get().log(Level.WARNING, "Error de operación", e);
                JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Validación", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void menuCatalogo(BookController bookController, User user) throws Exception {
        boolean admin = isAdmin(user);
        while (true) {
            String op = JOptionPane.showInputDialog(admin
                    ? "CATALOGO\n1.Crear libro\n2.Listar\n3.Filtrar por autor\n4.Filtrar por categoria\n5.Editar libro\n6.Activar/Inactivar libro\n7.Eliminar libro\n0.Volver"
                    : "CATALOGO\n2.Listar\n3.Filtrar por autor\n4.Filtrar por categoria\n0.Volver");
            if (op == null || "0".equals(op)) return;
            if ("1".equals(op)) {
                requireAdmin(user);
                String isbn = promptRequiredString("ISBN");
                if (isbn == null) continue;
                if (bookController.existsByIsbn(isbn)) {
                    JOptionPane.showMessageDialog(null, "ISBN duplicado: ya existe un libro con ese ISBN", "Validación", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                String titulo = promptRequiredString("Título");
                if (titulo == null) continue;
                String autor = promptRequiredString("Autor");
                if (autor == null) continue;
                String categoria = promptRequiredString("Categoría");
                if (categoria == null) continue;
                Integer totales = promptRequiredInt("Ejemplares totales");
                if (totales == null) continue;
                Integer disponibles = promptRequiredInt("Ejemplares disponibles");
                if (disponibles == null) continue;
                Double precio = promptRequiredDouble("Precio referencia");
                if (precio == null) continue;

                Book b = new Book(
                        isbn,
                        titulo,
                        autor,
                        categoria,
                        totales,
                        disponibles,
                        precio,
                        true,
                        LocalDateTime.now()
                );
                bookController.create(b);
                JOptionPane.showMessageDialog(null, "Libro creado");
            } else if ("2".equals(op)) {
                List<Book> books = bookController.list();
                JOptionPane.showMessageDialog(null, TablePrinter.books(books));
            } else if ("3".equals(op)) {
                String autor = promptRequiredString("Autor a filtrar");
                if (autor == null) continue;
                JOptionPane.showMessageDialog(null, TablePrinter.books(bookController.filterByAutor(autor)));
            } else if ("4".equals(op)) {
                String categoria = promptRequiredString("Categoria a filtrar");
                if (categoria == null) continue;
                JOptionPane.showMessageDialog(null, TablePrinter.books(bookController.filterByCategoria(categoria)));
            } else if ("5".equals(op) || "6".equals(op)) {
                requireAdmin(user);
                Long id = promptRequiredLong("ID del libro");
                if (id == null) continue;
                Book current = bookController.list().stream().filter(bk -> id.equals(bk.getId())).findFirst().orElse(null);
                if (current == null) {
                    JOptionPane.showMessageDialog(null, "Libro no encontrado");
                    continue;
                }
                if ("5".equals(op)) {
                    String titulo = promptRequiredString("Titulo");
                    if (titulo == null) continue;
                    String autor = promptRequiredString("Autor");
                    if (autor == null) continue;
                    String categoria = promptRequiredString("Categoria");
                    if (categoria == null) continue;
                    Integer totales = promptRequiredInt("Ejemplares totales");
                    if (totales == null) continue;
                    Integer disponibles = promptRequiredInt("Ejemplares disponibles");
                    if (disponibles == null) continue;
                    Double precio = promptRequiredDouble("Precio referencia");
                    if (precio == null) continue;
                    current.setTitulo(titulo);
                    current.setAutor(autor);
                    current.setCategoria(categoria);
                    current.setEjemplaresTotales(totales);
                    current.setEjemplaresDisponibles(disponibles);
                    current.setPrecioReferencia(precio);
                    bookController.update(current);
                    JOptionPane.showMessageDialog(null, "Libro actualizado");
                } else {
                    current.setActivo(!current.isActivo());
                    bookController.update(current);
                    JOptionPane.showMessageDialog(null, "Libro ahora esta: " + (current.isActivo() ? "ACTIVO" : "INACTIVO"));
                }
            } else if ("7".equals(op)) {
                requireAdmin(user);
                Long id = promptRequiredLong("ID del libro a eliminar");
                if (id == null) continue;
                int confirm = JOptionPane.showConfirmDialog(null, "¿Eliminar libro ID " + id + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) continue;
                bookController.delete(id);
                JOptionPane.showMessageDialog(null, "Libro eliminado");
            } else {
                JOptionPane.showMessageDialog(null, "Opción inválida");
            }
        }
    }

    private static void menuUsuarios(UserController userController) throws Exception {
        while (true) {
            String op = JOptionPane.showInputDialog("USUARIOS\n1.Crear usuario\n2.Listar usuarios\n3.Editar usuario\n4.Eliminar usuario\n0.Volver");
            if (op == null || "0".equals(op)) return;
            if ("1".equals(op)) {
                User u = new User();
                String username = promptRequiredString("Username");
                if (username == null) continue;
                String password = promptRequiredPassword("Password");
                if (password == null) continue;
                u.setUsername(username);
                u.setPassword(password);
                userController.create(u);
                JOptionPane.showMessageDialog(null, "Usuario creado con defaults");
            } else if ("2".equals(op)) {
                JOptionPane.showMessageDialog(null, TablePrinter.users(userController.list()));
            } else if ("3".equals(op)) {
                Long id = promptRequiredLong("ID usuario");
                if (id == null) continue;
                String username = promptRequiredString("Nuevo username");
                if (username == null) continue;
                String password = promptRequiredPassword("Nuevo password");
                if (password == null) continue;
                String estado = promptEstado();
                if (estado == null) continue;
                Role role = promptRole();
                if (role == null) continue;
                User u = new User();
                u.setId(id);
                u.setUsername(username);
                u.setPassword(password);
                u.setEstado(estado.toUpperCase());
                u.setRole(role);
                userController.update(u);
                JOptionPane.showMessageDialog(null, "Usuario actualizado");
            } else if ("4".equals(op)) {
                Long id = promptRequiredLong("ID usuario a eliminar");
                if (id == null) continue;
                userController.delete(id);
                JOptionPane.showMessageDialog(null, "Usuario eliminado");
            } else {
                JOptionPane.showMessageDialog(null, "Opción inválida");
            }
        }
    }

    private static void menuSocios(MemberController memberController, User user) throws Exception {
        boolean admin = isAdmin(user);
        while (true) {
            String op = JOptionPane.showInputDialog(admin
                    ? "SOCIOS\n1.Crear socio\n2.Listar socios\n3.Editar socio\n4.Eliminar socio\n0.Volver"
                    : "SOCIOS\n2.Listar socios\n0.Volver");
            if (op == null || "0".equals(op)) return;
            if ("1".equals(op)) {
                requireAdmin(user);
                Member m = new Member();
                String nombre = promptRequiredString("Nombre");
                if (nombre == null) continue;
                String documento = promptRequiredString("Documento");
                if (documento == null) continue;
                String email = promptOptionalString("Email");
                String telefono = promptOptionalString("Telefono");
                m.setNombre(nombre);
                m.setDocumento(documento);
                m.setEmail(email);
                m.setTelefono(telefono);
                memberController.create(m);
                JOptionPane.showMessageDialog(null, "Socio creado");
            } else if ("2".equals(op)) {
                JOptionPane.showMessageDialog(null, TablePrinter.members(memberController.list()));
            } else if ("3".equals(op)) {
                requireAdmin(user);
                Long id = promptRequiredLong("ID socio");
                if (id == null) continue;
                String nombre = promptRequiredString("Nombre");
                if (nombre == null) continue;
                String documento = promptRequiredString("Documento");
                if (documento == null) continue;
                String email = promptOptionalString("Email");
                String telefono = promptOptionalString("Telefono");
                String estado = promptEstado();
                if (estado == null) continue;
                Member m = new Member();
                m.setId(id);
                m.setNombre(nombre);
                m.setDocumento(documento);
                m.setEmail(email);
                m.setTelefono(telefono);
                m.setEstado(estado.toUpperCase());
                memberController.update(m);
                JOptionPane.showMessageDialog(null, "Socio actualizado");
            } else if ("4".equals(op)) {
                requireAdmin(user);
                Long id = promptRequiredLong("ID socio a eliminar");
                if (id == null) continue;
                memberController.delete(id);
                JOptionPane.showMessageDialog(null, "Socio eliminado");
            } else {
                JOptionPane.showMessageDialog(null, "Opción inválida");
            }
        }
    }

    private static void menuPrestamos(LoanController loanController) throws Exception {
        while (true) {
            String op = JOptionPane.showInputDialog("PRESTAMOS\n1.Prestar libro\n2.Devolver libro\n3.Listar vencidos\n0.Volver");
            if (op == null || "0".equals(op)) return;
            if ("1".equals(op)) {
                JOptionPane.showMessageDialog(null, "Consulte IDs antes de prestar:\n\n1) Catalogo -> Listar libros\n2) Socios -> Listar socios");
                Long libroId = promptRequiredLong("ID libro");
                if (libroId == null) continue;
                Long socioId = promptRequiredLong("ID socio");
                if (socioId == null) continue;
                Loan l = loanController.prestar(libroId, socioId);
                JOptionPane.showMessageDialog(null, "Prestamo creado ID: " + l.getId());
            } else if ("2".equals(op)) {
                Long prestamoId = promptRequiredLong("ID prestamo");
                if (prestamoId == null) continue;
                Loan l = loanController.devolver(prestamoId);
                JOptionPane.showMessageDialog(null, "Devolucion ok. Multa: " + l.getMulta());
            } else if ("3".equals(op)) {
                List<Loan> vencidos = loanController.vencidos();
                if (vencidos.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No hay préstamos vencidos actualmente.");
                } else {
                    JOptionPane.showMessageDialog(null, TablePrinter.loans(vencidos));
                }
            } else {
                JOptionPane.showMessageDialog(null, "Opción inválida");
            }
        }
    }

    private static String promptRequiredString(String label) {
        while (true) {
            String value = JOptionPane.showInputDialog(label);
            if (value == null) return null;
            if (!value.trim().isEmpty()) return value.trim();
            JOptionPane.showMessageDialog(null, label + " es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String promptOptionalString(String label) {
        String value = JOptionPane.showInputDialog(label);
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static Integer promptRequiredInt(String label) {
        while (true) {
            String value = promptRequiredString(label);
            if (value == null) return null;
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, label + " debe ser numérico entero", "Validación", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static String promptRequiredPassword(String label) {
        while (true) {
            JPasswordField passwordField = new JPasswordField();
            int option = JOptionPane.showConfirmDialog(
                    null,
                    passwordField,
                    label,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (option != JOptionPane.OK_OPTION) return null;
            String value = new String(passwordField.getPassword()).trim();
            if (!value.isEmpty()) return value;
            JOptionPane.showMessageDialog(null, label + " es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static Long promptRequiredLong(String label) {
        while (true) {
            String value = promptRequiredString(label);
            if (value == null) return null;
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, label + " debe ser numérico entero", "Validación", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static Double promptRequiredDouble(String label) {
        while (true) {
            String value = promptRequiredString(label);
            if (value == null) return null;
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, label + " debe ser numérico (ej: 120000 o 120000.5)", "Validación", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static Role promptRole() {
        while (true) {
            String role = promptRequiredString("Rol (ADMIN/ASISTENTE)");
            if (role == null) return null;
            try {
                return Role.valueOf(role.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, "Rol invalido. Use ADMIN o ASISTENTE", "Validación", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static String promptEstado() {
        Object[] options = {"ACTIVO", "INACTIVO"};
        Object selected = JOptionPane.showInputDialog(
                null,
                "Seleccione estado",
                "Estado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        return selected == null ? null : selected.toString();
    }

    private static boolean isAdmin(User user) {
        return user != null && user.getRole() == Role.ADMIN;
    }

    private static void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new IllegalStateException("Operación permitida solo para ADMIN");
        }
    }

    private static void ensureDefaultUsers(UserController userController) throws SQLException {
        List<User> users = userController.list();
        User oldAdmin = users.stream().filter(u -> "admin".equalsIgnoreCase(u.getUsername())).findFirst().orElse(null);
        if (oldAdmin != null) {
            userController.delete(oldAdmin.getId());
            users = userController.list();
        }

        User admin = users.stream().filter(u -> "admin_nuevo".equalsIgnoreCase(u.getUsername())).findFirst().orElse(null);
        User assistant = users.stream().filter(u -> "asistente1".equalsIgnoreCase(u.getUsername())).findFirst().orElse(null);

        if (admin == null) {
            User newAdmin = new User();
            newAdmin.setUsername("admin_nuevo");
            newAdmin.setPassword("admin2026");
            newAdmin.setRole(Role.ADMIN);
            newAdmin.setEstado("ACTIVO");
            newAdmin.setCreatedAt(LocalDateTime.now());
            userController.create(newAdmin);
        } else {
            admin.setPassword("admin2026");
            admin.setRole(Role.ADMIN);
            admin.setEstado("ACTIVO");
            userController.update(admin);
        }

        if (assistant == null) {
            User newAssistant = new User();
            newAssistant.setUsername("asistente1");
            newAssistant.setPassword("1234");
            // role/estado/createdAt los completa el decorador
            userController.create(newAssistant);
        } else {
            assistant.setPassword("1234");
            assistant.setRole(Role.ASISTENTE);
            assistant.setEstado("ACTIVO");
            userController.update(assistant);
        }
    }
}
