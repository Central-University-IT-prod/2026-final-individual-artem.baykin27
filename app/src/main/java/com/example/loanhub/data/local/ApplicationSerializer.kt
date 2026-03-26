package com.example.loanhub.data.local

import com.example.loanhub.domain.model.Currency
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ApplicationSerializer {

    private val gson = Gson()

    fun toJson(applications: List<LoanApplication>): String = gson.toJson(applications)

    fun fromJson(json: String): List<LoanApplication> {
        if (json.isBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<LoanApplication>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun toCsv(applications: List<LoanApplication>): String {
        val headers = listOf(
            "id", "loanType", "fullName", "lastName", "firstName", "middleName",
            "passportSeries", "passportNumber", "issuedBy", "issueDate", "departmentCode",
            "inn", "registrationAddress", "snils", "email", "phone", "postalIndex",
            "organizationName", "organizationInn", "monthlyIncome", "monthlyIncomeCurrency",
            "loanAmount", "loanAmountCurrency", "termMonths", "propertyAddress", "carBrand"
        )
        val rows = applications.map { app ->
            listOf(
                app.id, app.loanType.name, app.fullName ?: "", app.lastName ?: "",
                app.firstName ?: "", app.middleName ?: "", app.passportSeries ?: "",
                app.passportNumber ?: "", app.issuedBy ?: "", app.issueDate ?: "",
                app.departmentCode ?: "", app.inn ?: "", app.registrationAddress ?: "",
                app.snils ?: "", app.email ?: "", app.phone ?: "", app.postalIndex ?: "",
                app.organizationName ?: "", app.organizationInn ?: "",
                app.monthlyIncome?.toString() ?: "", app.monthlyIncomeCurrency.code,
                app.loanAmount?.toString() ?: "", app.loanAmountCurrency.code,
                app.termMonths?.toString() ?: "", app.propertyAddress ?: "", app.carBrand ?: ""
            ).joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }
        }
        return (listOf(headers.joinToString(",")) + rows).joinToString("\n")
    }

    fun fromCsv(csv: String): List<LoanApplication> {
        val lines = csv.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()
        val headers = parseCsvLine(lines[0])
        return lines.drop(1).mapNotNull { line ->
            val values = parseCsvLine(line)
            if (values.size >= headers.size) {
                val map = headers.mapIndexed { i, h -> h to values.getOrElse(i) { "" } }.toMap()
                LoanApplicationDto(
                    id = map["id"] ?: "",
                    loanType = map["loanType"] ?: "CONSUMER",
                    fullName = map["fullName"]?.takeIf { it.isNotBlank() },
                    lastName = map["lastName"]?.takeIf { it.isNotBlank() },
                    firstName = map["firstName"]?.takeIf { it.isNotBlank() },
                    middleName = map["middleName"]?.takeIf { it.isNotBlank() },
                    passportSeries = map["passportSeries"]?.takeIf { it.isNotBlank() },
                    passportNumber = map["passportNumber"]?.takeIf { it.isNotBlank() },
                    issuedBy = map["issuedBy"]?.takeIf { it.isNotBlank() },
                    issueDate = map["issueDate"]?.takeIf { it.isNotBlank() },
                    departmentCode = map["departmentCode"]?.takeIf { it.isNotBlank() },
                    inn = map["inn"]?.takeIf { it.isNotBlank() },
                    registrationAddress = map["registrationAddress"]?.takeIf { it.isNotBlank() },
                    snils = map["snils"]?.takeIf { it.isNotBlank() },
                    email = map["email"]?.takeIf { it.isNotBlank() },
                    phone = map["phone"]?.takeIf { it.isNotBlank() },
                    postalIndex = map["postalIndex"]?.takeIf { it.isNotBlank() },
                    organizationName = map["organizationName"]?.takeIf { it.isNotBlank() },
                    organizationInn = map["organizationInn"]?.takeIf { it.isNotBlank() },
                    monthlyIncome = map["monthlyIncome"]?.toDoubleOrNull(),
                    monthlyIncomeCurrency = map["monthlyIncomeCurrency"] ?: "RUB",
                    loanAmount = map["loanAmount"]?.toDoubleOrNull(),
                    loanAmountCurrency = map["loanAmountCurrency"] ?: "RUB",
                    termMonths = map["termMonths"]?.toIntOrNull(),
                    propertyAddress = map["propertyAddress"]?.takeIf { it.isNotBlank() },
                    carBrand = map["carBrand"]?.takeIf { it.isNotBlank() }
                ).toDomain()
            } else null
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        for (i in line.indices) {
            when (line[i]) {
                '"' -> inQuotes = !inQuotes
                ',' -> if (!inQuotes) {
                    result.add(current.toString())
                    current = StringBuilder()
                } else current.append(line[i])
                else -> current.append(line[i])
            }
        }
        result.add(current.toString())
        return result
    }

    private data class LoanApplicationDto(
        val id: String,
        val loanType: String,
        val fullName: String?,
        val lastName: String?,
        val firstName: String?,
        val middleName: String?,
        val passportSeries: String?,
        val passportNumber: String?,
        val issuedBy: String?,
        val issueDate: String?,
        val departmentCode: String?,
        val inn: String?,
        val registrationAddress: String?,
        val snils: String?,
        val email: String?,
        val phone: String?,
        val postalIndex: String?,
        val organizationName: String?,
        val organizationInn: String?,
        val monthlyIncome: Double?,
        val monthlyIncomeCurrency: String,
        val loanAmount: Double?,
        val loanAmountCurrency: String,
        val termMonths: Int?,
        val propertyAddress: String?,
        val carBrand: String?
    ) {
        fun toDomain() = LoanApplication(
            id = id,
            loanType = try { LoanType.valueOf(loanType) } catch (_: Exception) { LoanType.CONSUMER },
            fullName = fullName,
            lastName = lastName,
            firstName = firstName,
            middleName = middleName,
            passportSeries = passportSeries,
            passportNumber = passportNumber,
            issuedBy = issuedBy,
            issueDate = issueDate,
            departmentCode = departmentCode,
            inn = inn,
            registrationAddress = registrationAddress,
            snils = snils,
            email = email,
            phone = phone,
            postalIndex = postalIndex,
            organizationName = organizationName,
            organizationInn = organizationInn,
            monthlyIncome = monthlyIncome,
            monthlyIncomeCurrency = try { Currency.valueOf(monthlyIncomeCurrency) } catch (_: Exception) { Currency.RUB },
            loanAmount = loanAmount,
            loanAmountCurrency = try { Currency.valueOf(loanAmountCurrency) } catch (_: Exception) { Currency.RUB },
            termMonths = termMonths,
            propertyAddress = propertyAddress,
            carBrand = carBrand
        )
    }
}
