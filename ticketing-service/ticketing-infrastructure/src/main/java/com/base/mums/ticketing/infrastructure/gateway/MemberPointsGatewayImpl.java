package com.base.mums.ticketing.infrastructure.gateway;
import com.base.mums.ticketing.domain.gateway.MemberPointsGateway;
import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.stereotype.Component;import org.springframework.web.client.RestTemplate;import org.springframework.web.context.request.*;import java.math.BigDecimal;import java.util.*;
@Component
public class MemberPointsGatewayImpl implements MemberPointsGateway {
 private final RestTemplate rest=new RestTemplate(); private final String url;
 public MemberPointsGatewayImpl(@Value("${member.service.url:http://localhost:8087}")String url){this.url=url;}
 public void earn(Long uid,BigDecimal amount,String no){call("/api/member/earn-points",uid,amount,no,"PURCHASE","购票获得积分");}
 public void reverse(Long uid,BigDecimal amount,String no){call("/api/member/reverse-points",uid,amount,no,"PURCHASE_REFUND","退款扣回购票积分");}
 private void call(String path,Long uid,BigDecimal amount,String no,String type,String remark){int points=amount==null?0:amount.intValue();if(points<=0)return;Map<String,Object>b=new LinkedHashMap<>();b.put("user_id",uid);b.put("points",points);b.put("type",type);b.put("ref_id",no);b.put("remark",remark);HttpHeaders h=new HttpHeaders();ServletRequestAttributes a=(ServletRequestAttributes)RequestContextHolder.getRequestAttributes();if(a!=null){String token=a.getRequest().getHeader(HttpHeaders.AUTHORIZATION);if(token!=null)h.set(HttpHeaders.AUTHORIZATION,token);}rest.postForObject(url+path,new HttpEntity<>(b,h),Map.class);}
}
