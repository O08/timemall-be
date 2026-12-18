package com.norm.timemall.app.base.enums;

public enum TransTypeEnum {
    COMMISSION("1","部落任务佣金"),
    OTHER("2","其他"),

    TRANSFER("3","交易"),
    TOPUP_OASIS("4","部落赞助"),
    OASIS_COLLECT_IN("5","部落收账"),
    TOPUP_MPS_FUND("6","合约基金充值"),
    MPS_FUND_TRANSFER("7","商单打款"),
    PLAN_ORDER_TRANSFER_TO_BRAND("8","平台单品打款"),
    PLAN_ORDER_PAY("9","单品付款"),
    REFUND("10","退款"),
    MILLSTONE_BILL_PAY("11","技能商品账单支付"),
    MILLSTONE_AFFILIATE_PAY("12","技能商品佣金"),
    PLAN_ORDER_AFFILIATE_PAY("13", "单品佣金"),
    PPC_BILL("15","ppc 打款"),
    OASIS_ADMIN_WITHDRAW("16","部落管理员取出资金"),
    VIRTUAL_PRODUCT_ORDER_PAY("17","虚拟商品付款"),
    VIRTUAL_REMITTANCE_TO_SELLER("18","虚拟商品平台汇款到卖家"),

    PROPOSAL_BILL_PAY("19", "提案账单支付"),
    SUBSCRIPTION_BILL_PAY("20", "订阅账单支付"),
    SUBSCRIPTION_BILL_REMITTANCE("21", "订阅账单平台汇款到卖家"),
    BUY_ELECTRICITY_PAY("22", "购买源能"),
    BUY_BLUE_VIP_PAY("23", "购买会员"),
    PAY_OASIS_MEMBERSHIP("24","订阅部落会员"),
    OASIS_MEMBERSHIP_REFUND("25","部落会员退款"),

    PAY_OASIS_EMPLOYEE("26", "支付薪资、福利"),
    OASIS_BUY_EQUITY("27", "购买权益"),

    OASIS_WRITE_OFF_EQUITY("28", "核销权益"),
    OASIS_REDEEM_EQUITY("29", "回收权益"),

    SPONSOR_BRAND("30", "赞助打赏"),
    PHYSICAL_REMITTANCE_TO_SELLER("31","实物商品平台汇款到卖家"),

    PHYSICAL_ORDER_PAY("32","实物商品付款"),

    PHYSICAL_ORDER_ITEM_REFUND("33","实物商品退款"),
    ;
    private String mark;
    private String desc;

    TransTypeEnum(String mark, String desc) {
        this.mark = mark;
        this.desc = desc;
    }

    public String getMark() {
        return mark;
    }

    public void setMark(String mark) {
        this.mark = mark;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
