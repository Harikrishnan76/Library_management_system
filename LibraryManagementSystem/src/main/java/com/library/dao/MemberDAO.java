package com.library.dao;

import com.library.entity.Member;
import java.util.List;

public interface MemberDAO {
    boolean addMember(Member member) throws Exception;
    List<Member> getAllMembers() throws Exception;
    Member getMemberById(int id) throws Exception;
    boolean updateMember(Member member) throws Exception;
    boolean deleteMember(int id) throws Exception;
}
