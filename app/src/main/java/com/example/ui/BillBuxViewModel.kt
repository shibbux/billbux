package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BillBuxDatabase
import com.example.data.UserPreferences
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.PersonEntity
import com.example.data.entity.QuantityEntryEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.BillingType
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.data.model.ServiceType
import com.example.data.repository.BillBuxRepository
import com.example.data.repository.DashboardSummary
import com.example.data.repository.PersonFinancialSummary
import com.example.data.repository.SettlementCalculation
import com.example.util.FinancialMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed class AppLaunchState {
    object Loading : AppLaunchState()
    object NeedsOnboarding : AppLaunchState()
    data class Ready(val userName: String) : AppLaunchState()
}

enum class NavigationTab(val title: String) {
    HOME("Home"),
    PEOPLE("People"),
    ATTENDANCE("Attendance"),
    REPORTS("Reports"),
    MORE("More")
}

class BillBuxViewModel(application: Application) : AndroidViewModel(application) {
    val database = BillBuxDatabase.getDatabase(application)
    val preferences = UserPreferences(application)
    val repository = BillBuxRepository(database)

    private val _launchState = MutableStateFlow<AppLaunchState>(AppLaunchState.Loading)
    val launchState: StateFlow<AppLaunchState> = _launchState.asStateFlow()

    private val _currentTab = MutableStateFlow(NavigationTab.HOME)
    val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

    private val _userName = MutableStateFlow(preferences.getUserName())
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _currentLanguage = MutableStateFlow(com.example.util.AppLanguage.fromCode(preferences.getLanguage()))
    val currentLanguage: StateFlow<com.example.util.AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(lang: com.example.util.AppLanguage) {
        _currentLanguage.value = lang
        preferences.saveLanguage(lang.code)
    }

    val activePeople: StateFlow<List<PersonEntity>> = repository.peopleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPeople: StateFlow<List<PersonEntity>> = repository.allPeopleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentPayments: StateFlow<List<PaymentEntity>> = repository.recentPaymentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.paymentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _dashboardSummary = MutableStateFlow(
        DashboardSummary(0L, 0L, 0L, 0, 0L)
    )
    val dashboardSummary: StateFlow<DashboardSummary> = _dashboardSummary.asStateFlow()

    private val _selectedPersonId = MutableStateFlow<Long?>(null)
    val selectedPersonId: StateFlow<Long?> = _selectedPersonId.asStateFlow()

    private val _selectedPersonSummary = MutableStateFlow<PersonFinancialSummary?>(null)
    val selectedPersonSummary: StateFlow<PersonFinancialSummary?> = _selectedPersonSummary.asStateFlow()

    // Guards against rapid double submission
    private val actionMutex = Mutex()
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _selectedDate = MutableStateFlow(FinancialMath.getTodayDateStr())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(FinancialMath.getCurrentPeriodStr())
    val selectedPeriod: StateFlow<String> = _selectedPeriod.asStateFlow()

    init {
        checkOnboardingStatus()
        refreshDashboard()
    }

    private fun checkOnboardingStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val completed = preferences.isOnboardingCompleted()
            val name = preferences.getUserName()
            if (completed && name.isNotBlank()) {
                _userName.value = name
                _launchState.value = AppLaunchState.Ready(name)
            } else {
                _launchState.value = AppLaunchState.NeedsOnboarding
            }
        }
    }

    fun completeOnboarding(name: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.length < 2) {
            onError("Please enter a valid name (at least 2 characters).")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val saved = preferences.saveOnboarding(trimmed)
            if (saved) {
                _userName.value = trimmed
                _launchState.value = AppLaunchState.Ready(trimmed)
                launch(Dispatchers.Main) { onSuccess() }
            } else {
                launch(Dispatchers.Main) { onError("Failed to save profile. Please try again.") }
            }
        }
    }

    fun updateProfileName(name: String, onResult: (Boolean) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.length < 2) {
            onResult(false)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val success = preferences.updateUserName(trimmed)
            if (success) {
                _userName.value = trimmed
                if (_launchState.value is AppLaunchState.Ready) {
                    _launchState.value = AppLaunchState.Ready(trimmed)
                }
            }
            launch(Dispatchers.Main) { onResult(success) }
        }
    }

    fun selectTab(tab: NavigationTab) {
        _currentTab.value = tab
        if (tab == NavigationTab.HOME) {
            refreshDashboard()
        }
    }

    fun setSelectedDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun setSelectedPeriod(periodStr: String) {
        _selectedPeriod.value = periodStr
    }

    fun selectPerson(personId: Long?) {
        _selectedPersonId.value = personId
        if (personId != null) {
            refreshPersonSummary(personId)
        } else {
            _selectedPersonSummary.value = null
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val summary = repository.getDashboardSummary()
                _dashboardSummary.value = summary
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun refreshPersonSummary(personId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val summary = repository.getPersonSummary(personId)
                _selectedPersonSummary.value = summary
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addPerson(
        name: String,
        phone: String?,
        serviceType: ServiceType,
        billingType: BillingType,
        baseRatePaise: Long,
        unit: String,
        paidLeavesAllowed: Int = 0,
        isDailyPaidLeaveEligible: Boolean = false,
        startDate: String = FinancialMath.getTodayDateStr(),
        paymentDueDayOfMonth: Int = 1,
        initialAdvancePaise: Long = 0L,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            onError("Name is required.")
            return
        }
        if (baseRatePaise <= 0L) {
            onError("Rate or salary must be greater than zero.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    _isSubmitting.value = true
                    val person = PersonEntity(
                        name = trimmedName,
                        phone = phone?.trim()?.ifBlank { null },
                        serviceType = serviceType,
                        billingType = billingType,
                        baseRatePaise = baseRatePaise,
                        unit = unit,
                        paidLeavesAllowedPerMonth = paidLeavesAllowed,
                        isDailyPaidLeaveEligible = isDailyPaidLeaveEligible,
                        startDate = startDate,
                        paymentDueDayOfMonth = paymentDueDayOfMonth
                    )
                    val newPersonId = repository.insertPerson(person)
                    if (initialAdvancePaise > 0L) {
                        repository.recordPayment(
                            personId = newPersonId,
                            amountPaise = initialAdvancePaise,
                            type = PaymentType.ADVANCE_GIVEN,
                            method = PaymentMethod.CASH,
                            dateStr = startDate,
                            note = "Opening advance at joining"
                        )
                    }
                    refreshDashboard()
                    launch(Dispatchers.Main) { onSuccess() }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) { onError(e.message ?: "Failed to add person") }
                } finally {
                    _isSubmitting.value = false
                }
            }
        }
    }

    fun updatePerson(person: PersonEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (person.name.trim().isEmpty()) {
            onError("Name cannot be empty.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    _isSubmitting.value = true
                    repository.updatePerson(person.copy(name = person.name.trim()))
                    refreshPersonSummary(person.id)
                    refreshDashboard()
                    launch(Dispatchers.Main) { onSuccess() }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) { onError(e.message ?: "Failed to update person") }
                } finally {
                    _isSubmitting.value = false
                }
            }
        }
    }

    fun archivePerson(personId: Long, archived: Boolean, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setPersonArchived(personId, archived)
            refreshDashboard()
            launch(Dispatchers.Main) { onDone() }
        }
    }

    fun markAttendance(
        personId: Long,
        dateStr: String,
        status: AttendanceStatus,
        note: String? = null,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    repository.markAttendance(personId, dateStr, status, note)
                    refreshPersonSummary(personId)
                    refreshDashboard()
                    launch(Dispatchers.Main) { onDone() }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun recordQuantityEntry(
        personId: Long,
        dateStr: String,
        qtyMilli: Long,
        ratePaise: Long,
        isSkipped: Boolean = false,
        note: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isSkipped && qtyMilli <= 0L) {
            onError("Quantity must be greater than zero or marked as skipped.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    _isSubmitting.value = true
                    repository.recordQuantityEntry(personId, dateStr, qtyMilli, ratePaise, isSkipped, note)
                    refreshPersonSummary(personId)
                    refreshDashboard()
                    launch(Dispatchers.Main) { onSuccess() }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) { onError(e.message ?: "Failed to record quantity") }
                } finally {
                    _isSubmitting.value = false
                }
            }
        }
    }

    fun recordPayment(
        personId: Long,
        amountPaise: Long,
        type: PaymentType,
        method: PaymentMethod,
        dateStr: String = FinancialMath.getTodayDateStr(),
        note: String? = null,
        targetBillId: Long? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (amountPaise <= 0L) {
            onError("Amount must be greater than zero.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    _isSubmitting.value = true
                    repository.recordPayment(
                        personId = personId,
                        amountPaise = amountPaise,
                        type = type,
                        method = method,
                        dateStr = dateStr,
                        note = note,
                        targetBillId = targetBillId
                    )
                    refreshPersonSummary(personId)
                    refreshDashboard()
                    launch(Dispatchers.Main) { onSuccess() }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) { onError(e.message ?: "Failed to record payment") }
                } finally {
                    _isSubmitting.value = false
                }
            }
        }
    }

    fun getSettlementCalculation(
        personId: Long,
        period: String,
        additionsPaise: Long = 0L,
        onResult: (SettlementCalculation) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val calc = repository.calculateSettlement(personId, period, additionsPaise)
            launch(Dispatchers.Main) { onResult(calc) }
        }
    }

    fun executeSettlement(
        personId: Long,
        period: String,
        amountPaidPaise: Long,
        advanceToAdjustPaise: Long,
        method: PaymentMethod,
        note: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            actionMutex.withLock {
                try {
                    _isSubmitting.value = true
                    repository.executeSettlement(
                        personId = personId,
                        period = period,
                        amountPaidPaise = amountPaidPaise,
                        advanceToAdjustPaise = advanceToAdjustPaise,
                        paymentMethod = method,
                        note = note
                    )
                    refreshPersonSummary(personId)
                    refreshDashboard()
                    launch(Dispatchers.Main) { onSuccess() }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) { onError(e.message ?: "Failed to settle month") }
                } finally {
                    _isSubmitting.value = false
                }
            }
        }
    }
}
