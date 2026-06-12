package com.hmdp.service.impl;

import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.SeckillVoucher;
import com.hmdp.entity.VoucherOrder;
import com.hmdp.mapper.VoucherOrderMapper;
import com.hmdp.service.ISeckillVoucherService;
import com.hmdp.service.IVoucherOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.service.IVoucherService;
import com.hmdp.utils.ILock;
import com.hmdp.utils.RedisIdWorker;
import com.hmdp.utils.SimpleRedisLock;
import com.hmdp.utils.UserHolder;
import org.springframework.aop.framework.AopContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderService {

    @Resource
    private ISeckillVoucherService seckillVoucherService;

    @Resource
    private RedisIdWorker redisIdWorker;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result seckillVoucher(Long voucherId) {
        //1. query for the voucher
        SeckillVoucher seckillVoucher = seckillVoucherService.getById(voucherId);
        //2. check out the valid time
        if(seckillVoucher.getBeginTime().isAfter(LocalDateTime.now()) || seckillVoucher.getEndTime().isBefore(LocalDateTime.now())) {
            return Result.fail("The voucher is not available");
        }
        //3. check out the stock
        if(seckillVoucher.getStock() < 1) {
            return Result.fail("The voucher is out of stock");
        }

        Long userId = UserHolder.getUser().getId();

        ILock lock = new SimpleRedisLock(stringRedisTemplate, "order:" + userId);
        //4. try to get the lock
        boolean isLock = lock.tryLock(1200);

        if(!isLock) {
            return Result.fail("The voucher is locked");
        }

        try {
            IVoucherOrderService proxy = (IVoucherOrderService) AopContext.currentProxy();
            return proxy.getResult(voucherId);
        } finally {
            lock.unlock();
        }

    }

    @Transactional
    public Result getResult(Long voucherId) {
        //4. check out if the user has already purchased
        Long id = UserHolder.getUser().getId();
        int count = query().eq("user_id", id).eq("voucher_id", voucherId).count();
        if(count > 0) {
            return Result.fail("The user has already purchased");
        }

        //5. reduce the stock
        boolean success = seckillVoucherService.update()
                .setSql("stock = stock - 1")
                .eq("voucher_id", voucherId).gt("stock", 0)
                .update();
        if(!success) {
            return Result.fail("The voucher is out of stock");
        }
        //6. create an order
        VoucherOrder voucherOrder = new VoucherOrder();
        //6.1. userId
        UserDTO user = UserHolder.getUser();
        voucherOrder.setUserId(user.getId());
        //6.2. voucherId
        voucherOrder.setVoucherId(voucherId);
        //6.3. orderId
        long order = redisIdWorker.nextId("order");
        voucherOrder.setId(order);
        save(voucherOrder);
        //7. return the order id
        return Result.ok(order);
    }
}
