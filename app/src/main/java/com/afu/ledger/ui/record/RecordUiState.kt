package com.afu.ledger.ui.record

import com.afu.ledger.domain.model.Account
import com.afu.ledger.domain.model.Category
import com.afu.ledger.domain.model.Money
import com.afu.ledger.domain.model.TransType

data class RecordUiState(
    val type: TransType = TransType.EXPENSE,
    val amountInput: String = "",
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedAccountId: Long? = null,
    /** 转账的转入账户；非转账类型时为 null。 */
    val transferAccountId: Long? = null,
    val note: String = "",
    val occurredAt: Long = System.currentTimeMillis(),
    val isEditing: Boolean = false,
    /** 提交中：主按钮置灰并拒绝重复提交。 */
    val saving: Boolean = false,
    val error: String? = null,
) {
    val isTransfer: Boolean get() = type == TransType.TRANSFER

    val parsedAmount: Money? get() = Money.parseYuan(amountInput)?.takeIf { it.isPositive() }

    /** 转出与转入不能是同一个账户。 */
    val transferInvalid: Boolean
        get() = isTransfer && transferAccountId != null && transferAccountId == selectedAccountId

    val canSave: Boolean
        get() = !saving &&
            parsedAmount != null &&
            selectedAccountId != null &&
            if (isTransfer) {
                transferAccountId != null && !transferInvalid
            } else {
                selectedCategoryId != null
            }

    companion object {
        /**
         * 面板关闭后再次打开时的「新一笔」状态。
         *
         * **分类必须从全量分类里按新笔的类型（支出）重新过滤**，不能沿用上一次面板
         * 残留的 `categories` —— 那份列表是按上一次的类型（可能是收入）过滤出来的，
         * 直接带过来就会出现「类型显示支出、分类网格却是收入分类」的脱节。
         * 抽成纯函数是为了能直接单测这条规则。
         */
        fun newEntryState(
            accounts: List<Account>,
            allCategories: List<Category>,
            isEditing: Boolean = false,
        ): RecordUiState {
            val expenseCategories = allCategories.filter { it.type == TransType.EXPENSE }
            return RecordUiState(
                accounts = accounts,
                categories = expenseCategories,
                selectedAccountId = accounts.firstOrNull()?.id,
                selectedCategoryId = expenseCategories.firstOrNull()?.id,
                isEditing = isEditing,
            )
        }
    }
}
