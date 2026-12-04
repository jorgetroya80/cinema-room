package org.example.cinema.controller

import org.springframework.boot.test.context.SpringBootTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class SeatsControllerTest(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `GET seats return 9 x 9 room with all 81 seats available`() {
        mockMvc.get("/seats").andExpect {
            status { isOk() }
            content { contentType("application/json") }
            jsonPath("$.total_rows") { value(9) }
            jsonPath("$.total_columns") { value(9) }
            jsonPath("$.available_seats.length()") { value(81) }
            jsonPath("$.available_seats[0].row") { value(1) }
            jsonPath("$.available_seats[0].column") { value(1) }
            jsonPath("$.available_seats[1].column") { value(2) }
            jsonPath("$.available_seats[80].row") { value(9) }
            jsonPath("$.available_seats[80].column") { value(9) }
            jsonPath("$.available_seats[0].price") { value(10) }
            jsonPath("$.available_seats[80].price") { value(8) }
        }
    }
}
