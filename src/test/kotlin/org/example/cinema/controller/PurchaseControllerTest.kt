package org.example.cinema.controller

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
class PurchaseControllerTest(@Autowired private val mockMvc: MockMvc) {

    private fun purchase(row: Int, column: Int) =
        mockMvc.post("/purchase") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"row": $row, "column": $column}"""
        }

    @Test
    fun `purchase front row seat cost 10`() {
        purchase(3, 4).andExpect {
            status { isOk() }
            jsonPath("$.token") { exists() }
            jsonPath("$.ticket.row") { value(3) }
            jsonPath("$.ticket.column") { value(4) }
            jsonPath("$.ticket.price") { value(10) }
        }
    }

    @Test
    fun `purchase back row seat costs 8`() {
        purchase(5, 7).andExpect {
            status { isOk() }
            jsonPath("$.ticket.price") { value(8) }
        }
    }

    @Test
    fun `purchasing same seat twice returns 400`() {
        purchase(3, 4)
        purchase(3, 4).andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("The ticket has been already purchased!") }
        }
    }

    @Test
    fun `out of bounds row or column returns 400`() {
        listOf(15 to 4, 0 to 4, 4 to 10, 4 to 0).forEach { (row, column) ->
            purchase(row, column).andExpect {
                status { isBadRequest() }
                jsonPath("$.error") { value("The number of a row or a column is out of bounds!") }
            }
        }
    }

    @Test
    fun `purchased seat disappears from seats list`() {
        purchase(1, 1)
        mockMvc.get("/seats").andExpect {
            jsonPath("$.available_seats.length()") { value(80) }
            jsonPath("$.available_seats[0].column") { value(2) }
        }
    }
}

