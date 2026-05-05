package com.libronova.dao;

import com.libronova.model.Member;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MemberDao {
    Member create(Member member) throws SQLException;
    Member update(Member member) throws SQLException;
    void deleteById(Long id) throws SQLException;
    List<Member> findAll() throws SQLException;
    Optional<Member> findById(Long id) throws SQLException;
}
