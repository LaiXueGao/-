package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Address;
import com.gk.erandrunning.mapper.AddressMapper;
import com.gk.erandrunning.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        // Set all user's addresses to non-default
        LambdaUpdateWrapper<Address> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Address::getUserId, userId).set(Address::getIsDefault, 0);
        this.update(wrapper);

        // Set specific address to default
        LambdaUpdateWrapper<Address> defaultWrapper = new LambdaUpdateWrapper<>();
        defaultWrapper.eq(Address::getId, addressId).set(Address::getIsDefault, 1);
        this.update(defaultWrapper);
    }
}
