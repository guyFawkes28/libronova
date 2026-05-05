package com.libronova.service;

import com.libronova.dao.MemberDao;
import com.libronova.exception.BusinessException;
import com.libronova.exception.NotFoundException;
import com.libronova.model.Member;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MemberService {
    private final MemberDao memberDao;

    public MemberService(MemberDao memberDao) {
        this.memberDao = memberDao;
    }

    public Member create(Member member) throws SQLException {
        if (member.getEstado() == null) member.setEstado("ACTIVO");
        validateEstado(member.getEstado());
        if (member.getCreatedAt() == null) member.setCreatedAt(LocalDateTime.now());
        return memberDao.create(member);
    }

    public List<Member> list() throws SQLException {
        return memberDao.findAll();
    }

    public Member update(Member member) throws SQLException {
        memberDao.findById(member.getId()).orElseThrow(() -> new NotFoundException("Socio no existe"));
        validateEstado(member.getEstado());
        return memberDao.update(member);
    }

    public void delete(Long id) throws SQLException {
        memberDao.findById(id).orElseThrow(() -> new NotFoundException("Socio no existe"));
        memberDao.deleteById(id);
    }

    private void validateEstado(String estado) {
        if (!"ACTIVO".equalsIgnoreCase(estado) && !"INACTIVO".equalsIgnoreCase(estado)) {
            throw new BusinessException("Estado invalido para socio. Use ACTIVO o INACTIVO");
        }
    }
}
