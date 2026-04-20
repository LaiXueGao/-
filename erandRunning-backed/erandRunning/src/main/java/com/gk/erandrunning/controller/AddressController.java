package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Address;
import com.gk.erandrunning.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @GetMapping("/list")
    public Result<List<Address>> list(HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        return Result.success(addressService.list(wrapper));
    }

    @GetMapping("/detail")
    public Result<Address> detail(Long id) {
        return Result.success(addressService.getById(id));
    }

    @PostMapping("/create")
    public Result create(@RequestBody Address address, HttpServletRequest request) {
        address.setUserId(getUserId(request));
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressService.save(address);
            if(address.getIsDefault() == 1) {
                addressService.setDefaultAddress(address.getUserId(), address.getId());
            }
        } else {
             addressService.save(address);
        }
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Address address, HttpServletRequest request) {
        address.setUserId(getUserId(request));
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressService.setDefaultAddress(address.getUserId(), address.getId());
        }
        addressService.updateById(address);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(@RequestBody Address address) {
        addressService.removeById(address.getId());
        return Result.success();
    }
}
