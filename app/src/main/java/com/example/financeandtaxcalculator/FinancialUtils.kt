package com.example.financeandtaxcalculator


data class TaxResult(
    val net_sales: Double,
    val pajak_rp: Double
)

fun calculateTax(total: Double, persenPajak: Double): TaxResult {

    val netSales = total / (1 + (persenPajak / 100))
    val pajakRp = total - netSales
    return TaxResult(netSales, pajakRp)
}


data class DiscountResult(
    val total_diskon: Int,
    val total_harga_setelah_diskon: Int
)

fun calculateHierarchicalDiscount(discounts: IntArray, totalSebelumDiskon: Int): DiscountResult {
    var price = totalSebelumDiskon.toDouble()
    
    for (discount in discounts) {
        val discountAmount = price * (discount.toDouble() / 100)
        price -= discountAmount
    }
    
    val finalPrice = price.toInt()
    val totalDiscount = totalSebelumDiskon - finalPrice
    
    return DiscountResult(totalDiscount, finalPrice)
}


data class RevenueShareResult(
    val net_untuk_resto: Double,
    val share_untuk_ojol: Double
)

fun calculateRevenueShare(hargaSebelumMarkup: Double, markupPersen: Double, sharePersen: Double): RevenueShareResult {
    val hargaJual = hargaSebelumMarkup * (1 + (markupPersen / 100))
    val shareOjol = hargaJual * (sharePersen / 100)
    val netResto = hargaJual - shareOjol
    
    return RevenueShareResult(netResto, shareOjol)
}


data class FinanceIn(
    val id: Int,
    val date: String,
    val amount: Int
)

data class FinanceOut(
    val id: Int,
    val date: String,
    val amount: Int
)

data class FinanceStatement(
    val date: String,
    val amount_in: Int,
    val amount_out: Int,
    val balance: Int
)

fun generateFinanceStatement(
    uangMasuk: List<FinanceIn>,
    uangKeluar: List<FinanceOut>,
    startDate: String? = null,
    endDate: String? = null
): List<FinanceStatement> {

    val allDates = (uangMasuk.map { it.date } + uangKeluar.map { it.date })
        .distinct()
        .sorted()
        
    var currentBalance = 0
    val statementList = mutableListOf<FinanceStatement>()
    
    for (date in allDates) {

        val dailyIn = uangMasuk
            .filter { it.date == date }
            .sumOf { it.amount }
            

        val dailyOut = uangKeluar
            .filter { it.date == date }
            .sumOf { it.amount }
        

        currentBalance += (dailyIn - dailyOut)
        

        if (startDate != null && date < startDate) continue
        if (endDate != null && date > endDate) continue
        
        statementList.add(
            FinanceStatement(
                date = date,
                amount_in = dailyIn,
                amount_out = dailyOut,
                balance = currentBalance
            )
        )
    }
    
    return statementList
}
