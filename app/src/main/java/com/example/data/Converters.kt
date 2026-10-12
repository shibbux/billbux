package com.example.data

import androidx.room.TypeConverter
import com.example.data.model.AttendanceStatus
import com.example.data.model.BillStatus
import com.example.data.model.BillingType
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.data.model.ServiceType

class Converters {
    @TypeConverter
    fun fromServiceType(value: ServiceType?): String? = value?.name

    @TypeConverter
    fun toServiceType(value: String?): ServiceType? =
        value?.let { runCatching { enumValueOf<ServiceType>(it) }.getOrDefault(ServiceType.OTHER) }

    @TypeConverter
    fun fromBillingType(value: BillingType?): String? = value?.name

    @TypeConverter
    fun toBillingType(value: String?): BillingType? =
        value?.let { runCatching { enumValueOf<BillingType>(it) }.getOrDefault(BillingType.MONTHLY_SALARY) }

    @TypeConverter
    fun fromAttendanceStatus(value: AttendanceStatus?): String? = value?.name

    @TypeConverter
    fun toAttendanceStatus(value: String?): AttendanceStatus? =
        value?.let { runCatching { enumValueOf<AttendanceStatus>(it) }.getOrDefault(AttendanceStatus.PRESENT) }

    @TypeConverter
    fun fromPaymentType(value: PaymentType?): String? = value?.name

    @TypeConverter
    fun toPaymentType(value: String?): PaymentType? =
        value?.let { runCatching { enumValueOf<PaymentType>(it) }.getOrDefault(PaymentType.BILL_PAYMENT) }

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod?): String? = value?.name

    @TypeConverter
    fun toPaymentMethod(value: String?): PaymentMethod? =
        value?.let { runCatching { enumValueOf<PaymentMethod>(it) }.getOrDefault(PaymentMethod.CASH) }

    @TypeConverter
    fun fromBillStatus(value: BillStatus?): String? = value?.name

    @TypeConverter
    fun toBillStatus(value: String?): BillStatus? =
        value?.let { runCatching { enumValueOf<BillStatus>(it) }.getOrDefault(BillStatus.UNPAID) }
}
