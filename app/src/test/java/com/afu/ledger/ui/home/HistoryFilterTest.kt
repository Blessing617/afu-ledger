package com.afu.ledger.ui.home

import com.afu.ledger.domain.model.Money
import com.afu.ledger.domain.model.Transaction
import com.afu.ledger.domain.model.TransType
import com.afu.ledger.util.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** 明细页列表过滤：日期 + 账户叠加、转账按两端归属。 */
class HistoryFilterTest {

    private val zone = ZoneId.systemDefault()

    private fun at(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli() + 12 * 3600_000

    private val today = LocalDate.now(zone)
    private val yesterday = today.minusDays(1)

    private fun tx(id: Long, accountId: Long, day: LocalDate, transferTo: Long? = null) = Transaction(
        id = id,
        accountId = accountId,
        categoryId = 1,
        type = if (transferTo != null) TransType.TRANSFER else TransType.EXPENSE,
        amount = Money(1000),
        occurredAt = at(day),
        createdAt = at(day),
        updatedAt = at(day),
        transferAccountId = transferTo,
    )

    // 微信 3 笔（今天 1、昨天 2），现金 2 笔（今天 1、昨天 1），工资卡→消费卡转账 1 笔（今天）
    private val all = listOf(
        tx(1, accountId = 10, day = today),
        tx(2, accountId = 10, day = yesterday),
        tx(3, accountId = 10, day = yesterday),
        tx(4, accountId = 20, day = today),
        tx(5, accountId = 20, day = yesterday),
        tx(6, accountId = 30, day = today, transferTo = 40),
    )

    @Test
    fun `无筛选显示全部`() {
        assertEquals(all, filterHistoryList(all, null, null))
    }

    @Test
    fun `按账户筛选`() {
        val result = filterHistoryList(all, null, 10)
        assertEquals(listOf(1L, 2L, 3L), result.map { it.id })
    }

    @Test
    fun `日期与账户叠加`() {
        val dayKey = DateFormatter.dayKey(at(yesterday))
        val result = filterHistoryList(all, dayKey, 10)
        assertEquals(listOf(2L, 3L), result.map { it.id })
    }

    @Test
    fun `只按日期筛选`() {
        val dayKey = DateFormatter.dayKey(at(today))
        val result = filterHistoryList(all, dayKey, null)
        assertEquals(listOf(1L, 4L, 6L), result.map { it.id })
    }

    @Test
    fun `转账按两端归属`() {
        // 转入端命中
        assertEquals(listOf(6L), filterHistoryList(all, null, 40).map { it.id })
        // 转出端命中
        assertEquals(listOf(6L), filterHistoryList(all, null, 30).map { it.id })
        // 无关账户不含该转账
        val wechat = filterHistoryList(all, null, 10).map { it.id }
        assertTrue(6L !in wechat)
    }
}
