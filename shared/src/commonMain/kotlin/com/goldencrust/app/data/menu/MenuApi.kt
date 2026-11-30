package com.goldencrust.app.data.menu

import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import com.goldencrust.app.data.menu.dto.MenuItemDto
import com.goldencrust.app.data.menu.dto.PagedDto
import com.goldencrust.app.data.network.apiCall
import com.goldencrust.app.data.network.toApiException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

class MenuApi(private val client: HttpClient) {
    suspend fun getMenuItems(page: Int, pageSize: Int): PagedDto<MenuItemDto> = apiCall {
        val response = client.get("/api/menu-items") {
            parameter("page", page)
            parameter("pageSize", pageSize)
        }
        if (!response.status.isSuccess()) throw response.toApiException()
        response.body()
    }

    suspend fun getMenuItem(id: Long): MenuItemDetailDto = apiCall {
        val response = client.get("/api/menu-items/$id")
        if (!response.status.isSuccess()) throw response.toApiException()
        response.body()
    }
}