# BillBux — Definitive Architecture & Accounting Implementation Plan

A production-grade, offline-first Android application for household staff management, attendance tracking, daily quantity billing, salary settlements, and expense analytics.

---

## User Review & Confirmed Principles

> [!IMPORTANT]
> The following core product, UX, and architectural decisions are strictly preserved:

- **Confirmed Decision 1 (Native Framework)**: 100% Native Android using Kotlin 2.x, Jetpack Compose Material 3, and Room SQLite with KSP. No framework migrations.
- **Confirmed Decision 2 (Zero Sample Data)**: Start completely clean with zero mock records. Dashboard and tabs display purposeful, polished empty states with primary action triggers.
- **Confirmed Decision 3 (Offline-First Storage)**: 100% functional without internet connectivity. Room SQLite handles all structured ledger entities; SharedPreferences handles persistent onboarding and profile state.
- **Confirmed Decision 4 (Exact Branding)**: Use the provided BillBux logo asset throughout the app (welcome splash, top bar, settlement bills, settings) alongside the emerald green (`#00875A`), dark teal (`#0F4C3A`), white, and gold-yellow (`#F59E0B`) color system.
- **Confirmed Decision 5 (Permanent First-Launch Onboarding)**: The name onboarding screen is evaluated before UI rendering. Once saved, `onboarding_completed` is permanently committed and will never display again across restarts or app updates.
- **Confirmed Decision 6 (Integer Paise Monetary Precision)**: All monetary figures stored as `Long` integer paise (1 INR = 100 paise) with zero floating-point math. Timezone is anchored to `Asia/Kolkata`.

---

## 1. Accounting Architecture & Ledger Data Model

To prevent double counting, ledger drift, and loss of historical auditability, BillBux uses an **itemized bill and payment-allocation ledger model**.

### Database Schema (Room SQLite)

```
┌────────────────────────────────────────────────────────────────────────┐
│                              people                                    │
├────────────────────────────────────────────────────────────────────────┤
│ id (PK, Auto) │ name: TEXT │ phone: TEXT? │ service_type: TEXT         │
│ billing_type: TEXT (MONTHLY_SALARY | DAILY_RATE | QUANTITY_BASED)      │
│ base_rate_paise: INTEGER │ unit: TEXT                                  │
│ paid_leaves_allowed_per_month: INTEGER (default 0)                     │
│ is_daily_paid_leave_eligible: INTEGER (0 or 1, default 0)             │
│ start_date: TEXT (YYYY-MM-DD) │ notes: TEXT? │ is_archived: INTEGER    │
└──────────┬──────────────┬──────────────┬──────────────┬────────────────┘
           │ 1:N          │ 1:N          │ 1:N          │ 1:N
           ▼              ▼              ▼              ▼
┌──────────────────┐ ┌────────────────┐ ┌────────────────┐ ┌─────────────┐
│    attendance    │ │quantity_entries│ │     bills      │ │  payments   │
├──────────────────┤ ├────────────────┤ ├────────────────┤ ├─────────────┤
│ id (PK, Auto)    │ │ id (PK, Auto)  │ │ id (PK, Auto)  │ │id (PK, Auto)│
│ person_id (FK)   │ │ person_id (FK) │ │ person_id (FK) │ │person_id(FK)│
│ date_str:YYYYMMDD│ │ date_str:YYYYMM│ │ period:YYYY-MM │ │date_str     │
│ status: TEXT     │ │ qty_milli: INT │ │ gross_paise:INT│ │amount_paise │
│ (PRESENT, ABSENT,│ │ rate_paise: INT│ │ status: TEXT   │ │type: TEXT   │
│  PAID_LEAVE,     │ │ amount_paise:IN│ │ note: TEXT?    │ │method: TEXT │
│  UNPAID_LEAVE)   │ │ is_skipped: INT│ └───────┬────────┘ │note: TEXT?  │
│ [UNIQUE:         │ └────────────────┘         │ 1:N      └──────┬──────┘
│  person_id,date] │                            ▼                 │
└──────────────────┘                   ┌────────────────────┐     │ 1:N
                                       │payment_allocations │◄────┘
                                       ├────────────────────┤
                                       │ id (PK, Auto)      │
                                       │ payment_id (FK)    │
                                       │ bill_id (FK)       │
                                       │ allocated_paise:INT│
                                       └────────────────────┘
                                                ▲ 1:N
                                                │
                                       ┌────────┴───────────┐
                                       │settlement_snapshots│
                                       ├────────────────────┤
                                       │ id (PK, Auto)      │
                                       │ person_id (FK)     │
                                       │ bill_id (FK, UNIQUE│
                                       │ period: YYYY-MM    │
                                       │ gross_bill_paise   │
                                       │ opening_due_paise  │
                                       │ advance_adj_paise  │
                                       │ paid_at_settle_pais│
                                       │ closing_due_paise  │
                                       │ settled_at_millis  │
                                       └────────────────────┘
```

- **`PaymentType` Categories**:
  1. `BILL_PAYMENT`: Outflow from user directly paying pending bills.
  2. `ADVANCE_GIVEN`: Money given in advance. Recorded as worker advance credit asset.
  3. `ADVANCE_ADJUSTMENT`: Accounting entry applying an existing advance toward a bill. Decrements advance asset balance and satisfies bill debt without cash outflow.
  4. `CORRECTION_REFUND`: Correction transaction (positive or negative) to fix entry mistakes.
- **Constraints & Cascades**:
  - `attendance`: Unique index `(person_id, date_str)`.
  - `settlement_snapshots`: Unique index `(person_id, period)`.
  - Foreign keys use `ForeignKey.RESTRICT` to prevent accidental deletion of historical records. Soft archiving (`is_archived = 1`) is used when removing workers from active rosters.

---

## 2. Universal Accounting Formulas & Dashboard Derivations

### Balance Formula (Per Person)

1. **Total Billed to Date ($B_{total}$)**:
   $$B_{total} = \sum_{\text{all bills}} \text{gross\_paise} + \sum \text{Correction Debits} - \sum \text{Correction Credits}$$
2. **Total Bill Payments & Settlements ($P_{total}$)**:
   $$P_{total} = \sum_{\text{BILL\_PAYMENT allocations}} \text{allocated\_paise} + \sum_{\text{ADVANCE\_ADJUSTMENT allocations}} \text{allocated\_paise}$$
3. **Current Outstanding Pending Due ($D_{pending}$)**:
   $$D_{pending} = B_{total} - P_{total}$$
   *(If $D_{pending} > 0$, user owes worker. If $D_{pending} < 0$, user has overpaid bills).*
4. **Advance Held by Worker ($A_{held}$)**:
   $$A_{held} = \sum \text{ADVANCE\_GIVEN} - \sum \text{ADVANCE\_ADJUSTMENT}$$
5. **Net Position with Worker ($N_{position}$)**:
   $$N_{position} = D_{pending} - A_{held}$$

### Dashboard Pending Totals
- **Total Pending Dues Card**:
  $$\text{Dashboard Pending Total} = \sum_{P \in \text{People}} \max(0, D_{pending}(P))$$
- **Total Advance Card**:
  $$\text{Dashboard Advance Total} = \sum_{P \in \text{People}} \max(0, A_{held}(P))$$
- **Current Month Total Bills Card**:
  $$\text{Current Month Bills} = \sum_{P \in \text{People}} \text{Current Month Gross Bill}(P)$$

---

## 3. Category Billing Rules & Leave Eligibility

### A. Monthly Salary Workers (e.g. Maid, Cook, Driver)
- **Base Rate**: `base_rate_paise` = Monthly Salary $S_{base}$.
- **Paid Leave Allowance**: Configured quota $Q_{paid}$ (default 0 or user-set, e.g. 2 days/month).
- **Attendance Categories**:
  - $N_{present}$: Days marked Present.
  - $N_{paid}$: Days marked Paid Leave. Allowed paid days = $\min(N_{paid}, Q_{paid})$.
  - Excess paid leave automatically shifts to unpaid leave.
  - $N_{unpaid}$: Days marked Unpaid Leave.
  - $N_{absent}$: Days marked Absent.
- **Strict No-Double-Deduction Rule**:
  $$\text{Deductible Days } N_{deduct} = N_{unpaid} + N_{absent} + \max(0, N_{paid} - Q_{paid})$$
  $$\text{Leave Deduction } D_{unpaid} = \text{round}\left(\frac{N_{deduct} \times S_{base}}{D_{month}}\right)$$
  *(where $D_{month}$ is the exact calendar length of the month: 28, 29, 30, or 31).*
  $$\text{Gross Bill } B_{gross} = S_{base} - D_{unpaid} + \text{Additions}$$

### B. Daily Rate Workers (e.g. Gardener, Car Washer, Daily Helper)
- **Base Rate**: `base_rate_paise` = Daily Rate $R_{daily}$.
- **Paid Leave Eligibility**: Explicit flag `is_daily_paid_leave_eligible` (default `false`).
- **Billable Days Calculation**:
  $$\text{Billable Days} = N_{present} + (\text{if } \text{is\_daily\_paid\_leave\_eligible} \text{ then } N_{paid} \text{ else } 0)$$
- **Absent Handling**: Absent days are simply **not billed**; no negative deductions are applied.
  $$\text{Gross Bill } B_{gross} = (\text{Billable Days} \times R_{daily}) + \text{Additions}$$

### C. Quantity-Based Vendors (e.g. Milk, Newspaper)
- **Base Rate**: Unit rate snapshot per entry.
- Skipped deliveries have `quantity = 0`, `is_skipped = 1`.
  $$\text{Gross Bill } B_{gross} = \sum_{\text{entries in month}} \text{amount\_paise}$$

---

## 4. Integer-Only Fixed-Point Quantity Precision

To prevent floating-point rounding decay:
1. **Quantity Storage**: Stored as integer milli-units:
   $$\text{qty\_milli} = \text{round}(\text{decimalQuantity} \times 1000)$$
   *(e.g., 2.500 litres = 2,500 milli-units; 0.750 kg = 750 milli-units).*
2. **Unit Rate**: Stored as integer paise per unit (e.g., ₹60.00/litre = 6,000 paise).
3. **Integer Half-Up Paise Multiplication**:
   $$\text{amount\_paise} = \frac{(\text{qty\_milli} \times \text{rate\_paise}) + 500}{1000}$$
   *(100% integer arithmetic; zero IEEE 754 float drift).*

---

## 5. Settlement Snapshots & Post-Settlement Ledger Preservation

- When a settlement is marked for period `YYYY-MM`:
  - An immutable record is saved into `settlement_snapshots`.
  - The snapshot freezes the exact state at closing time: opening dues, deductions, advances adjusted, and payment made.
- **Post-Settlement Adjustments**:
  - If a user records a later payment or correction for that month, **the historical snapshot is NEVER mutated or overwritten**.
  - A new `payments` record is created with a `payment_allocations` entry linked to that bill.
  - The live outstanding balance updates dynamically while keeping the audit trail pristine.

---

## 6. Worked Examples with Exact Expected Results

### Example 1: Partially Paid Bill
- **Setup**: Ramesh (Maid), Monthly Salary: ₹10,000 (1,000,000 paise). Full attendance in October.
- **Bill Generated**: October 2026 Bill = 1,000,000 paise (₹10,000.00).
- **Payment #1**: User pays ₹4,000 (400,000 paise) via UPI on 2 Nov.
  - `Payment`: amount = 400,000 paise, type = `BILL_PAYMENT`.
  - `PaymentAllocation`: bill_id = Oct Bill, allocated = 400,000 paise.
- **Expected Results**:
  - Oct Bill Paid: ₹4,000.00 | Oct Bill Pending: ₹6,000.00 | Status: `PARTIALLY_PAID`.
  - Ramesh Pending Due: ₹6,000.00.
  - Dashboard Total Pending includes: ₹6,000.00.

### Example 2: Advance Followed by Adjustment
- **Setup**: Ramesh requests ₹2,000 advance on 15 Oct.
- **Advance Given**:
  - `Payment`: amount = 200,000 paise, type = `ADVANCE_GIVEN`.
  - Available Advance $A_{held}$ = ₹2,000.00. Pending Due $D_{pending}$ = ₹0.
- **Billing**: On 31 Oct, October Bill generated = ₹10,000.00.
- **Settlement with Advance Adjustment**:
  - User chooses to adjust ₹1,500 from the advance and pay the rest in cash.
  - `Payment`: amount = 150,000 paise, type = `ADVANCE_ADJUSTMENT`.
    - `PaymentAllocation`: allocated = 150,000 paise to Oct Bill.
  - `Payment`: amount = 850,000 paise, type = `BILL_PAYMENT` (Cash).
    - `PaymentAllocation`: allocated = 850,000 paise to Oct Bill.
- **Expected Results**:
  - Oct Bill: Paid = ₹10,000.00 (₹1,500 advance + ₹8,500 cash) | Pending = ₹0.00.
  - Ramesh Remaining Advance $A_{held}$: ₹2,000 - ₹1,500 = ₹500.00.
  - Ramesh Pending Due: ₹0.00.

### Example 3: Previous Month's Outstanding Balance
- **Setup**: September Bill was ₹10,000. Only ₹7,000 was paid in Sep. Closing Due = ₹3,000.
- **October Bill**: Base salary = ₹10,000.
- **Expected Results at October Settlement**:
  - Opening Due = ₹3,000.00.
  - Current Month Bill = ₹10,000.00.
  - Total Payable = ₹13,000.00.
  - When user pays ₹13,000: allocations automatically retire Sep Bill (₹3,000, now `PAID`) and Oct Bill (₹10,000, now `PAID`).

### Example 4: Unpaid Leave in 31-Day Month
- **Setup**: Monthly Salary = ₹12,000 (1,200,000 paise) in October (31 days). 3 days unpaid leave.
- **Calculation**:
  $$\text{Deduction} = \text{round}\left(\frac{3 \times 1,200,000}{31}\right) = \text{round}(116,129.03) = 116,129 \text{ paise (₹1,161.29)}$$
  $$\text{Gross Bill} = 1,200,000 - 116,129 = 1,083,871 \text{ paise (₹10,838.71)}$$
- **Expected Results**: October Bill gross amount = ₹10,838.71.

### Example 5: Paid Leave vs Unpaid Leave
- **Staff A (Monthly Salary with Quota)**:
  - Monthly Salary = ₹12,000 in October (31 days). 2 paid leaves allowed.
  - Staff takes 2 paid leave days and 1 unpaid leave day.
  - Paid leaves cost ₹0.
  - Unpaid leave deduction (1 day) = $\text{round}\left(\frac{1 \times 1,200,000}{31}\right) = 38,710$ paise (₹387.10).
  - October Bill = $1,200,000 - 38,710 = 1,161,290$ paise (₹11,612.90).
- **Staff B (Daily Rate Worker)**:
  - Daily rate = ₹200. Takes 1 day paid leave, but `is_daily_paid_leave_eligible = false`.
  - Worked 20 present days.
  - Billable days = 20 (paid leave not counted).
  - October Bill = $20 \times 20,000 = 400,000$ paise (₹4,000.00).

### Example 6: Finalized Settlement Followed by Later Payment
- **Setup**: On 1 Nov, Milk Vendor October bill of ₹2,400 is settled with a partial payment of ₹2,000.
- **Snapshot Created**:
  - `settlement_snapshots`: period = `2026-10`, gross = 240,000 paise, paid_at_settle = 200,000 paise, closing_due = 40,000 paise (₹400.00).
  - Historical snapshot is permanently frozen.
- **Later Payment on 5 Nov**:
  - User pays remaining ₹400 via UPI.
  - `Payment`: amount = 40,000 paise, type = `BILL_PAYMENT`.
  - `PaymentAllocation`: allocated = 40,000 paise to October Bill.
- **Expected Results**:
  - The historical Nov 1 snapshot remains intact showing closing_due = ₹400.
  - Live October Bill status transitions to `PAID` (Pending = ₹0).
  - Milk Vendor pending balance becomes ₹0.

---

## 7. Status & Tracking: Planned vs Implemented

| Component / Subsystem | Status | Scope & Verification |
| :--- | :--- | :--- |
| **Kotlin/Compose/Room Setup** | 🟡 PLANNED | App level build files verified; entities & DAOs to be created |
| **BillBux Logo & Theme Assets** | 🟡 PLANNED | Emerald/Teal/Gold M3 palette & logo drawable to be added |
| **Persistent Onboarding & Profile** | 🟡 PLANNED | Atomic splash check & SharedPreferences persistence |
| **Ledger & Settlement Entities** | 🟡 PLANNED | Room tables, foreign keys, unique indices & DAOs |
| **Fixed-Point Milli-Quantity Math** | 🟡 PLANNED | Integer-only quantity × rate math with zero float drift |
| **Dashboard & Bottom Navigation** | 🟡 PLANNED | 5-tab M3 navigation, dynamic cards & quick actions |
| **People, Attendance & Bills UI** | 🟡 PLANNED | Profile breakdown, calendar matrix, quick quantity chips |
| **Settlement Slips & PDF/CSV** | 🟡 PLANNED | Android `PdfDocument` & standard CSV share intents |
| **Unit & Robolectric Test Suite** | 🟡 PLANNED | Covering all 6 worked examples & edge cases |

*Note: In accordance with Google AI Studio Build standards, no component is marked "Implemented" or "Tested" until code is written, compiled, and verified via Gradle.*

---

## 8. Implementation Steps (Execution Phase)

1. **Step 1: Visual Assets & Branding**:
   - Create vector/drawable representation of the provided BillBux logo asset.
   - Configure M3 theme tokens (Emerald Green `#00875A`, Dark Teal `#0F4C3A`, Gold `#F59E0B`, Slate `#F8FAFC`).
   - Sync `strings.xml` and `metadata.json` with app name `BillBux`.
2. **Step 2: Database Layer & Ledger DAOs**:
   - Entities: `PersonEntity`, `AttendanceEntity`, `QuantityEntryEntity`, `BillEntity`, `PaymentEntity`, `PaymentAllocationEntity`, `SettlementSnapshotEntity`.
   - Implement DAOs with reactive `Flow`, atomic transactions, and uniqueness constraints.
3. **Step 3: User Preferences & Onboarding Flow**:
   - Implement `UserPreferences` with atomic disk commit for `onboarding_completed` and `user_name`.
   - Setup `AppUiState` in `MainActivity` with flicker-free splash state.
4. **Step 4: Financial Calculation Engine & Repository**:
   - Implement `BillBuxRepository` with fixed-point integer math, pro-rata calculations, and payment allocations.
5. **Step 5: UI Screens & Interaction**:
   - `WelcomeOnboardingScreen`: Logo, input validation, continue button.
   - `DashboardScreen`: Personalized greeting, real-time pending dues, quick actions grid, pending list.
   - `PeopleScreen` & `PersonProfileScreen`: Staff list, filters, profile with salary breakdown and tabs.
   - `AttendanceScreen`: Calendar matrix with color dots, daily bulk marking sheet.
   - `DailyQuantityScreen`: Quick chips, rate snapshot, skipped delivery toggle.
   - `PaymentDialog`: Allocation to bills, advance toggle, payment methods.
   - `SettlementScreen`: Comprehensive calculation breakdown, PDF bill generation, mark settled.
   - `ReportsScreen`: Monthly/yearly charts, expense by person donut chart, CSV export.
   - `MoreScreen`: Profile edit, backup/restore JSON, database stats.
6. **Step 6: Native PDF & CSV Export**:
   - `PdfDocument` generating formatted settlement slips.
   - CSV export with Android FileProvider sharing.
7. **Step 7: Automated Verification & Testing**:
   - Execute unit tests in `app/src/test/java/com/example/` verifying the 6 worked examples.
   - Run `compile_applet` to verify compilation.
