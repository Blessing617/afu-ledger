package com.afu.ledger.ui.record

import com.afu.ledger.domain.model.Account
import com.afu.ledger.domain.model.AccountType
import com.afu.ledger.domain.model.Category
import com.afu.ledger.domain.model.Money
import com.afu.ledger.domain.model.TransType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 「新一笔」的初始状态：类型必须是支出，分类必须是支出分类。
 *
 * 回归背景：reset() 曾把上一次按「收入」过滤过的分类列表原样带进新一笔，
 * 界面上出现「类型是支出、分类却是工资/奖金」的脱节。
 */
class RecordUiStateTest {

    private fun category(id: Long, name: String, type: TransType) = Category(
        id = id,
        name = name,
        type = type,
        iconKey = "more_horiz",
        colorArgb = 0xFF90A4AE,
        sortOrder = 0,
        preset = true,
    )

    private fun account(id: Long, name: String) = Account(
        id = id,
        name = name,
        type = AccountType.CASH,
        initialBalance = Money.ZERO,
        colorArgb = 0xFF4FC3F7,
        iconKey = "account_balance_wallet",
        createdAt = 0L,
    )

    private val allCategories = listOf(
        category(1, "餐饮", TransType.EXPENSE),
        category(2, "交通", TransType.EXPENSE),
        category(3, "工资", TransType.INCOME),
        category(4, "奖金", TransType.INCOME),
        category(5, "转账", TransType.TRANSFER),
    )

    private val accounts = listOf(account(10, "现金"), account(11, "微信"))

    @Test
    fun `新一笔类型为支出且分类都是支出分类`() {
        val state = RecordUiState.newEntryState(accounts, allCategories)
        assertEquals(TransType.EXPENSE, state.type)
        assertTrue(state.categories.all { it.type == TransType.EXPENSE })
        assertEquals(listOf("餐饮", "交通"), state.categories.map { it.name })
    }

    @Test
    fun `收入分类不残留到新一笔`() {
        // 模拟 bug 现场：上一次面板切到「收入」，categories 里全是收入分类
        val incomeResidue = allCategories.filter { it.type == TransType.INCOME }
        assertTrue(incomeResidue.all { it.type == TransType.INCOME })

        // reset 走的是全量分类重新过滤，而不是这份残留列表
        val state = RecordUiState.newEntryState(accounts, allCategories)
        assertTrue(state.categories.none { it.type == TransType.INCOME })
        assertEquals(1L, state.selectedCategoryId)
    }

    @Test
    fun `新一笔的输入字段全部回到默认值`() {
        val state = RecordUiState.newEntryState(accounts, allCategories)
        assertEquals("", state.amountInput)
        assertEquals("", state.note)
        assertNull(state.transferAccountId)
        assertNull(state.error)
        assertEquals(10L, state.selectedAccountId)
        assertEquals(1L, state.selectedCategoryId)
    }

    @Test
    fun `没有分类时选中分类为空但不崩溃`() {
        val state = RecordUiState.newEntryState(accounts, emptyList())
        assertTrue(state.categories.isEmpty())
        assertNull(state.selectedCategoryId)
    }
}
