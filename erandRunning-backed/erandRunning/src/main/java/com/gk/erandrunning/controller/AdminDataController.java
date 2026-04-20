package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Complaint;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.ComplaintService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminDataController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ComplaintService complaintService;

    @GetMapping("/data/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> result = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime yesterdayStart = now.minusDays(1).toLocalDate().atStartOfDay();

        LambdaQueryWrapper<Orders> todayOrderWrapper = new LambdaQueryWrapper<>();
        todayOrderWrapper.ge(Orders::getCreateTime, todayStart);
        List<Orders> todayOrders = orderService.list(todayOrderWrapper);
        Long todayOrderCount = (long) todayOrders.size();

        Set<Long> todayActiveUserIds = todayOrders.stream()
                .map(Orders::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Long activeUserCount = (long) todayActiveUserIds.size();

        LambdaQueryWrapper<Orders> yesterdayOrderWrapper = new LambdaQueryWrapper<>();
        yesterdayOrderWrapper.ge(Orders::getCreateTime, yesterdayStart)
                .lt(Orders::getCreateTime, todayStart);
        List<Orders> yesterdayOrders = orderService.list(yesterdayOrderWrapper);
        Long yesterdayOrderCount = (long) yesterdayOrders.size();

        Set<Long> yesterdayActiveUserIds = yesterdayOrders.stream()
                .map(Orders::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Long yesterdayUserCount = (long) yesterdayActiveUserIds.size();

        int orderTrend = yesterdayOrderCount > 0
                ? (int) Math.round(((todayOrderCount - yesterdayOrderCount) * 100.0) / yesterdayOrderCount)
                : 0;

        int userTrend = yesterdayUserCount > 0
                ? (int) Math.round(((activeUserCount - yesterdayUserCount) * 100.0) / yesterdayUserCount)
                : 0;

        LambdaQueryWrapper<Orders> todayRevenueWrapper = new LambdaQueryWrapper<>();
        todayRevenueWrapper.ge(Orders::getCreateTime, todayStart)
                .in(Orders::getStatus, Arrays.asList(3, 4));
        List<Orders> todayCompletedOrders = orderService.list(todayRevenueWrapper);
        BigDecimal todayRevenue = todayCompletedOrders.stream()
                .map(Orders::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LambdaQueryWrapper<Orders> yesterdayRevenueWrapper = new LambdaQueryWrapper<>();
        yesterdayRevenueWrapper.ge(Orders::getCreateTime, yesterdayStart)
                .lt(Orders::getCreateTime, todayStart)
                .in(Orders::getStatus, Arrays.asList(3, 4));
        List<Orders> yesterdayCompletedOrders = orderService.list(yesterdayRevenueWrapper);
        BigDecimal yesterdayRevenue = yesterdayCompletedOrders.stream()
                .map(Orders::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int revenueTrend = yesterdayRevenue.compareTo(BigDecimal.ZERO) > 0
                ? (int) Math.round(((todayRevenue.subtract(yesterdayRevenue)).multiply(new BigDecimal("100"))).divide(yesterdayRevenue, 0, BigDecimal.ROUND_HALF_UP).doubleValue())
                : 0;

        LambdaQueryWrapper<Complaint> complaintWrapper = new LambdaQueryWrapper<>();
        complaintWrapper.eq(Complaint::getStatus, 0);
        Long pendingComplaintCount = complaintService.count(complaintWrapper);

        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(createCard("今日总订单数", String.valueOf(todayOrderCount), orderTrend));
        cards.add(createCard("平台活跃用户", String.valueOf(activeUserCount), userTrend));
        cards.add(createCard("今日平台营收", "￥" + todayRevenue.setScale(2, BigDecimal.ROUND_HALF_UP), revenueTrend));
        cards.add(createCard("待处理客诉", String.valueOf(pendingComplaintCount), 0));
        result.put("cards", cards);

        String[] dayNames = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
        List<String> xAxis = new ArrayList<>();
        List<Integer> orderData = new ArrayList<>();
        List<Integer> completedData = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = now.toLocalDate().minusDays(i);
            LocalDateTime dayStart = day.atStartOfDay();
            LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();

            xAxis.add(dayNames[day.getDayOfWeek().getValue() % 7]);

            LambdaQueryWrapper<Orders> dayOrderWrapper = new LambdaQueryWrapper<>();
            dayOrderWrapper.ge(Orders::getCreateTime, dayStart)
                    .lt(Orders::getCreateTime, dayEnd);
            Long dayCount = orderService.count(dayOrderWrapper);
            orderData.add(dayCount.intValue());

            LambdaQueryWrapper<Orders> dayCompletedWrapper = new LambdaQueryWrapper<>();
            dayCompletedWrapper.ge(Orders::getCreateTime, dayStart)
                    .lt(Orders::getCreateTime, dayEnd)
                    .in(Orders::getStatus, Arrays.asList(3, 4));
            Long dayCompletedCount = orderService.count(dayCompletedWrapper);
            completedData.add(dayCompletedCount.intValue());
        }

        List<Map<String, Object>> series = new ArrayList<>();
        series.add(createSeries("总订单", orderData));
        series.add(createSeries("成交量", completedData));

        Map<String, Object> orderDataMap = new HashMap<>();
        orderDataMap.put("xAxis", xAxis);
        orderDataMap.put("series", series);
        result.put("orderData", orderDataMap);

        LambdaQueryWrapper<User> allUserWrapper = new LambdaQueryWrapper<>();
        allUserWrapper.eq(User::getStatus, 1);
        Long totalUserCount = userService.count(allUserWrapper);

        LambdaQueryWrapper<User> runnerWrapper = new LambdaQueryWrapper<>();
        runnerWrapper.eq(User::getStatus, 1);
        Long runnerCount = userService.count(runnerWrapper);

        LambdaQueryWrapper<User> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(User::getStatus, 1);
        Long studentCount = userService.count(studentWrapper);

        List<Map<String, Object>> userData = new ArrayList<>();
        userData.add(createPieData("接单骑手", runnerCount.intValue()));
        userData.add(createPieData("普通学生", studentCount.intValue()));
        userData.add(createPieData("教职工", Math.max(0, totalUserCount.intValue() - runnerCount.intValue() - studentCount.intValue())));

        Map<String, Object> userDataMap = new HashMap<>();
        userDataMap.put("data", userData);
        result.put("userData", userDataMap);

        return Result.success(result);
    }

    @GetMapping("/data/trend")
    public Result<Map<String, Object>> getTrendData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();

        List<String> xAxis = new ArrayList<>();
        List<Long> orderCountData = new ArrayList<>();
        List<Long> userCountData = new ArrayList<>();

        for (int month = 1; month <= currentMonth; month++) {
            xAxis.add(month + "月");

            LocalDateTime monthStart = LocalDateTime.of(currentYear, month, 1, 0, 0, 0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);

            LambdaQueryWrapper<Orders> monthOrderWrapper = new LambdaQueryWrapper<>();
            monthOrderWrapper.ge(Orders::getCreateTime, monthStart)
                    .lt(Orders::getCreateTime, monthEnd);
            Long monthOrderCount = orderService.count(monthOrderWrapper);
            orderCountData.add(monthOrderCount);

            LambdaQueryWrapper<User> monthUserWrapper = new LambdaQueryWrapper<>();
            monthUserWrapper.ge(User::getCreateTime, monthStart)
                    .lt(User::getCreateTime, monthEnd);
            Long monthUserCount = userService.count(monthUserWrapper);
            userCountData.add(monthUserCount);
        }

        List<Map<String, Object>> series = new ArrayList<>();
        series.add(createSeries("订单数", orderCountData));
        series.add(createSeries("用户数", userCountData));

        Map<String, Object> result = new HashMap<>();
        result.put("xAxis", xAxis);
        result.put("series", series);

        return Result.success(result);
    }

    @GetMapping("/data/revenue")
    public Result<Map<String, Object>> getRevenueData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Map<String, Object>> list = new ArrayList<>();

        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();
        for (int month = currentMonth; month >= 1; month--) {
            LocalDateTime monthStart = LocalDateTime.of(currentYear, month, 1, 0, 0, 0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);

            LambdaQueryWrapper<Orders> monthOrderWrapper = new LambdaQueryWrapper<>();
            monthOrderWrapper.ge(Orders::getCreateTime, monthStart)
                    .lt(Orders::getCreateTime, monthEnd)
                    .in(Orders::getStatus, Arrays.asList(3, 4));
            List<Orders> completedOrders = orderService.list(monthOrderWrapper);

            BigDecimal totalIncome = completedOrders.stream()
                    .map(Orders::getTotalAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal expense = totalIncome.multiply(new BigDecimal("0.15"));
            BigDecimal profit = totalIncome.subtract(expense);

            Map<String, Object> row = new HashMap<>();
            row.put("date", currentYear + "-" + String.format("%02d", month));
            row.put("totalIncome", totalIncome.setScale(2, BigDecimal.ROUND_HALF_UP));
            row.put("expense", expense.setScale(2, BigDecimal.ROUND_HALF_UP));
            row.put("profit", profit.setScale(2, BigDecimal.ROUND_HALF_UP));
            row.put("status", "已对账");
            list.add(row);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        return Result.success(result);
    }

    private Map<String, Object> createCard(String title, String value, int trend) {
        Map<String, Object> card = new HashMap<>();
        card.put("title", title);
        card.put("value", value);
        card.put("trend", trend);
        return card;
    }

    private Map<String, Object> createSeries(String name, List<?> data) {
        Map<String, Object> series = new HashMap<>();
        series.put("name", name);
        series.put("data", data);
        return series;
    }

    private Map<String, Object> createPieData(String name, int value) {
        Map<String, Object> pieData = new HashMap<>();
        pieData.put("name", name);
        pieData.put("value", value);
        return pieData;
    }
}
