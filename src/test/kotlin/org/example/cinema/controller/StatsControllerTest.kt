package org.example.cinema.controller

import com.jayway.jsonpath.JsonPath
import org.springframework.boot.test.context.SpringBootTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StatsControllerTest(@Autowired private val mockMvc: MockMvc) {

    private fun purchaseToken(row: Int, column: Int): String {
        val body = mockMvc.post("/purchase") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"row": $row, "column": $column}"""
        }.andReturn().response.contentAsString
        return JsonPath.read(body, "$.token")
    }

    private fun stats(password: String? = "super_secret") =
        mockMvc.get("/stats") {
            if (password != null) param("password", password)
        }

    @Test
    fun `missing or wrong password returns 401`() {
        listOf(null, "", "wrong").forEach { password ->
            stats(password).andExpect {
                status { isUnauthorized() }
                jsonPath("$.error") { value("The password is wrong!") }
            }
        }
    }

    @Test
    fun `stats start empty`() {
        stats().andExpect {
            status { isOk() }
            jsonPath("$.current_income") { value(0) }
            jsonPath("$.number_of_available_seats") { value(81) }
            jsonPath("$.number_of_purchased_tickets") { value(0) }
        }
    }

    @Test
    fun `stats count purchases`() {
        purchaseToken(1, 1)   // 10
        purchaseToken(1, 2)   // 10
        purchaseToken(5, 5)   // 8
        stats().andExpect {
            jsonPath("$.current_income") { value(28) }
            jsonPath("$.number_of_available_seats") { value(78) }
            jsonPath("$.number_of_purchased_tickets") { value(3) }
        }
    }

    @Test
    fun `returned ticket is removed from stats`() {
        val token = purchaseToken(1, 1)
        purchaseToken(5, 5)
        mockMvc.post("/return") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"token": "$token"}"""
        }
        stats().andExpect {
            jsonPath("$.current_income") { value(8) }
            jsonPath("$.number_of_available_seats") { value(80) }
            jsonPath("$.number_of_purchased_tickets") { value(1) }
        }
    }
}
