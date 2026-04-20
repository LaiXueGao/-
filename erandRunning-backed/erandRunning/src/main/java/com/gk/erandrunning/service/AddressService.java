package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.Address;

public interface AddressService extends IService<Address> {
    void setDefaultAddress(Long userId, Long addressId);
}
