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
class ReturnControllerTest(@Autowired private val mockMvc: MockMvc) {

    private fun purchaseToken(row: Int, column: Int): String {
        val body = mockMvc.post("/purchase") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"row": $row, "column": $column}"""
        }.andReturn().response.contentAsString
        return JsonPath.read(body, "$.token")
    }

    private fun returnTicket(token: String) =
        mockMvc.post("/return") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"token": "$token"}"""
        }


    @Test
    fun `return with valid token and give back the ticket`() {
        val token = purchaseToken(1, 2)
        returnTicket(token).andExpect {
            status { isOk() }
            jsonPath("$.returned_ticket.row") { value(1) }
            jsonPath("$.returned_ticket.column") { value(2) }
            jsonPath("$.returned_ticket.price") { value(10) }
        }
    }

    @Test
    fun `returned seat is available again`() {
        returnTicket(purchaseToken(1, 1))
        mockMvc.get("/seats").andExpect {
            status { isOk() }
            jsonPath("$.available_seats.length()") { value(81) }
        }
        purchaseToken(1, 1)
    }

    @Test
    fun `same token cannot be used twice`() {
        val token = purchaseToken(5, 5)
        returnTicket(token)
        returnTicket(token).andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("Wrong token!") }
        }
    }

    @Test
    fun `unknown or malformed token returns 400`() {
        listOf("e739267a-7031-4eed-a49c-65d8ac11f556", "invalid-token").forEach { token ->
            returnTicket(token).andExpect {
                status { isBadRequest() }
                jsonPath("$.error") { value("Wrong token!") }
            }
        }
    }
}
