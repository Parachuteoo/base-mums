package com.base.mums.member.infrastructure.persistence.converter;

import com.base.mums.member.domain.member.Member;
import com.base.mums.member.infrastructure.persistence.po.MemberPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MemberConverter {

    MemberConverter INSTANCE = Mappers.getMapper(MemberConverter.class);

    Member toDomain(MemberPO po);

    MemberPO toPO(Member domain);

    List<Member> toDomainList(List<MemberPO> poList);

    List<MemberPO> toPOList(List<Member> domainList);
}
