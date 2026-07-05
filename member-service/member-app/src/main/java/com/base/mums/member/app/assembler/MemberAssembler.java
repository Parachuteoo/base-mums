package com.base.mums.member.app.assembler;

import com.base.mums.member.app.dto.MemberDTO;
import com.base.mums.member.domain.member.Member;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MemberAssembler {

    MemberDTO toDTO(Member member);

    List<MemberDTO> toDTOList(List<Member> members);
}
