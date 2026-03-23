package com.evelolvetech.momproj.shared.network

object ApiEndpoints {
    
    object Auth {
        const val LOGIN = "/api/auth/login"
        const val REFRESH = "/api/auth/refresh"
        const val LOGOUT = "/api/auth/logout"
        const val REGISTER_MOM = "/api/auth/register/mom"
        const val REGISTER_DOCTOR = "/api/auth/register/doctor"
    }
    
    object Moms {
        const val PROFILE = "/api/moms/profile"
        const val SESSIONS = "/api/moms/sessions"
        const val CHECK_AUTHORIZATION = "/api/moms/check-authorization"
    }
    
    object Doctors {
        const val ALL = "/api/doctors"
        const val BY_ID = "/api/doctors/{id}"
        const val PROFILE = "/api/doctors/profile"
        const val AUTHORIZED = "/api/doctors?authorized=true"
        const val CHECK_AUTHORIZATION = "/api/doctors/check-authorization"
        
        fun byId(id: String): String = BY_ID.replace("{id}", id)
    }

    object GroupSessions {
        const val UPCOMING = "/api/sessions"
        const val SEARCH = "/api/sessions/search"
        const val BOOK = "/api/sessions/book"
        const val MY_BOOKINGS = "/api/sessions/my-bookings"
        const val MY_SUMMARY = "/api/sessions/my-summary"

        fun byId(id: String): String = "/api/sessions/$id"
        fun upcomingByCity(city: String): String = "$UPCOMING?city=$city"
        fun cancelBooking(bookingId: String): String = "/api/sessions/bookings/$bookingId"
        fun bookingFeedback(bookingId: String): String = "/api/sessions/bookings/$bookingId/feedback"
    }

    object DoctorSessions {
        const val MY_SESSIONS = "/api/doctor/sessions"
        const val CREATE = "/api/doctor/sessions"

        fun bookings(sessionId: String): String = "/api/doctor/sessions/$sessionId/bookings"
        fun complete(sessionId: String): String = "/api/doctor/sessions/$sessionId/complete"
        fun cancel(sessionId: String): String = "/api/doctor/sessions/$sessionId"
    }

    object Persona {
        const val STATUS = "/api/persona"
        const val UPDATE = "/api/persona/update"
        const val EXTRACT = "/api/persona/extract"
        const val CLUSTER = "/api/persona/cluster"
    }

    object Circles {
        const val MINE = "/api/circles/mine"
        const val RECOMMENDATIONS = "/api/circles/recommendations"

        fun join(circleId: String): String = "/api/circles/$circleId/join"
        fun leave(circleId: String): String = "/api/circles/$circleId/leave"
    }

    object Products {
        const val ALL = "/api/products"
        const val SEARCH = "/api/products/search"

        fun byId(id: String): String = "/api/products/$id"
        fun byCategory(categoryId: String): String = "/api/products/category/$categoryId"
    }

    object Categories {
        const val ALL = "/api/categories"
    }

    object Cart {
        const val GET = "/api/cart"
        const val ADD = "/api/cart/add"
        const val CLEAR = "/api/cart"

        fun updateItem(skuId: String): String = "/api/cart/item/$skuId"
        fun removeItem(skuId: String): String = "/api/cart/item/$skuId"
    }

    object Orders {
        const val ALL = "/api/orders"
        const val FROM_CART = "/api/orders/from-cart"

        fun byId(id: String): String = "/api/orders/$id"
    }

    object Ratings {
        const val CREATE = "/api/ratings"
        const val ALL_MINE = "/api/ratings/mine"

        fun byProduct(productId: String): String = "/api/ratings/product/$productId"
        fun myRating(productId: String): String = "/api/ratings/product/$productId/mine"
    }

    object Streaming {
        fun doctorStart(sessionId: String): String = "/api/streaming/start/$sessionId"
        fun doctorEnd(sessionId: String): String = "/api/streaming/end/$sessionId"
        fun momJoin(sessionId: String): String = "/api/streaming/join/$sessionId"
        fun roomInfo(sessionId: String): String = "/api/streaming/room/$sessionId"
    }

    object Venues {
        const val ALL = "/api/venues"
        const val SEARCH = "/api/venues/search"

        fun byId(id: String): String = "/api/venues/$id"
        fun byCityAndType(city: String, type: String): String = "/api/venues?city=$city&type=$type"
    }

    object EmergencyResources {
        const val ALL = "/api/emergency-resources"
    }
}
