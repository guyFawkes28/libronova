package com.libronova.controller;

import com.libronova.model.Member;
import com.libronova.service.MemberService;
import com.libronova.util.AppLogger;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class MemberController {
    private static final Logger LOG = AppLogger.get();
    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    public Member create(Member member) throws SQLException {
        LOG.info("HTTP POST /socios");
        return service.create(member);
    }

    public Member update(Member member) throws SQLException {
        LOG.info("HTTP PATCH /socios/" + member.getId());
        return service.update(member);
    }

    public void delete(Long id) throws SQLException {
        LOG.info("HTTP DELETE /socios/" + id);
        service.delete(id);
    }

    public List<Member> list() throws SQLException {
        LOG.info("HTTP GET /socios");
        return service.list();
    }
}
