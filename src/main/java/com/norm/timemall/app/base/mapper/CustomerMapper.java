package com.norm.timemall.app.base.mapper;

import com.norm.timemall.app.base.entity.CoreUserInfo;
import com.norm.timemall.app.base.entity.Customer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * (customer)数据Mapper
 *
 * @author kancy
 * @since 2022-10-24 19:38:28
 * @description 由 Mybatisplus Code Generator 创建
*/
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
@Update("update customer set password=#{u.password} where login_name=#{u.loginName}")
    void updatePasswordByUserName(@Param("u") Customer customer);
@Select("select c.id as userId,c.customer_name as username,c.password, b.id as brandId, b.avator as avatar, b.brand_name as brandName,b.hi_link_name as hiLinkName,b.hi_link_url as hiLinkUrl,b.handle,b.electricity from customer c inner join brand b on c.id=b.customer_id where c.id=#{uid}")
    CoreUserInfo selectUserInfoByUserId(@Param("uid") String userId);
}
