package com.example.data.model

enum class ServiceType(val displayName: String, val iconName: String) {
    MAID("Maid", "maid"),
    MILK_VENDOR("Milk Vendor", "milk"),
    CAR_WASHER("Car Washer", "car"),
    NEWSPAPER("Newspaper Boy", "newspaper"),
    HELPER("Helper", "helper"),
    GARDENER("Gardener", "gardener"),
    COOK("Cook", "cook"),
    DRIVER("Driver", "driver"),
    OTHER("Other", "other")
}

enum class BillingType(val displayName: String) {
    MONTHLY_SALARY("Monthly Salary"),
    DAILY_RATE("Daily Rate"),
    QUANTITY_BASED("Quantity Based")
}

enum class AttendanceStatus(val displayName: String) {
    PRESENT("Present"),
    ABSENT("Absent"),
    PAID_LEAVE("Paid Leave"),
    UNPAID_LEAVE("Unpaid Leave")
}

enum class PaymentType(val displayName: String) {
    BILL_PAYMENT("Bill Payment"),
    ADVANCE_GIVEN("Advance Given"),
    ADVANCE_ADJUSTMENT("Advance Adjusted"),
    REFUND_CORRECTION("Refund / Correction")
}

enum class PaymentMethod(val displayName: String) {
    CASH("Cash"),
    UPI("UPI"),
    BANK_TRANSFER("Bank"),
    CHEQUE("Cheque")
}

enum class BillStatus(val displayName: String) {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially Paid"),
    PAID("Paid")
}
