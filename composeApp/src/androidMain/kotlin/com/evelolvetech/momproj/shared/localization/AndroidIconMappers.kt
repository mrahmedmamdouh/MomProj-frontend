package com.evelolvetech.momproj.shared.localization

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import shared.localization.LocalizedIcon

fun getAndroidIconVector(key: String): ImageVector {
    return when (key) {
        LocalizedIcon.HOME.key -> Icons.Default.Home
        LocalizedIcon.HOME_OUTLINED.key -> Icons.Outlined.Home
        LocalizedIcon.STORE.key -> Icons.Default.Store
        LocalizedIcon.STORE_OUTLINED.key -> Icons.Outlined.Store
        LocalizedIcon.CART.key -> Icons.Default.ShoppingCart
        LocalizedIcon.CART_OUTLINED.key -> Icons.Outlined.ShoppingCart
        LocalizedIcon.PROFILE.key -> Icons.Default.Person
        LocalizedIcon.PROFILE_OUTLINED.key -> Icons.Outlined.Person
        LocalizedIcon.MORE.key -> Icons.Default.MoreHoriz
        LocalizedIcon.BACK.key -> Icons.AutoMirrored.Default.ArrowBack
        LocalizedIcon.FORWARD.key -> Icons.AutoMirrored.Default.ArrowForward
        LocalizedIcon.ADD.key -> Icons.Default.Add
        LocalizedIcon.EDIT.key -> Icons.Default.Edit
        LocalizedIcon.DELETE.key -> Icons.Default.Delete
        LocalizedIcon.CLOSE.key -> Icons.Default.Close
        LocalizedIcon.MENU.key -> Icons.Default.Menu
        LocalizedIcon.SEARCH.key -> Icons.Default.Search
        LocalizedIcon.FILTER.key -> Icons.Default.FilterList
        LocalizedIcon.SORT.key -> Icons.AutoMirrored.Default.Sort
        LocalizedIcon.LOGIN.key -> Icons.AutoMirrored.Default.Login
        LocalizedIcon.LOGOUT.key -> Icons.AutoMirrored.Default.Logout
        LocalizedIcon.LOCK.key -> Icons.Default.Lock
        LocalizedIcon.UNLOCK.key -> Icons.Default.LockOpen
        LocalizedIcon.VISIBILITY.key -> Icons.Default.Visibility
        LocalizedIcon.VISIBILITY_OFF.key -> Icons.Default.VisibilityOff
        LocalizedIcon.SECURITY.key -> Icons.Default.Security
        LocalizedIcon.EMAIL.key -> Icons.Default.Email
        LocalizedIcon.PHONE.key -> Icons.Default.Phone
        LocalizedIcon.LOCATION.key -> Icons.Default.LocationOn
        LocalizedIcon.CALENDAR.key -> Icons.Default.DateRange
        LocalizedIcon.TIME.key -> Icons.Default.Schedule
        LocalizedIcon.MEDICAL.key -> Icons.Default.LocalHospital
        LocalizedIcon.DOCTOR.key -> Icons.Default.MedicalServices
        LocalizedIcon.MEDICATION.key -> Icons.Default.Medication
        LocalizedIcon.HEART.key -> Icons.Default.Favorite
        LocalizedIcon.HEART_OUTLINED.key -> Icons.Outlined.FavoriteBorder
        LocalizedIcon.HEALTH.key -> Icons.Default.HealthAndSafety
        LocalizedIcon.EMERGENCY.key -> Icons.Default.Emergency
        LocalizedIcon.PREGNANCY.key -> Icons.Default.PregnantWoman
        LocalizedIcon.BABY.key -> Icons.Default.ChildCare
        LocalizedIcon.ERROR.key -> Icons.Default.Error
        LocalizedIcon.WARNING.key -> Icons.Default.Warning
        LocalizedIcon.INFO.key -> Icons.Default.Info
        LocalizedIcon.SUCCESS.key -> Icons.Default.Check
        LocalizedIcon.LOADING.key -> Icons.Default.Refresh
        LocalizedIcon.CHECK_CIRCLE.key -> Icons.Default.CheckCircle
        LocalizedIcon.ERROR_CIRCLE.key -> Icons.Default.Error
        LocalizedIcon.WARNING_CIRCLE.key -> Icons.Default.Warning
        LocalizedIcon.INFO_CIRCLE.key -> Icons.Default.Info
        LocalizedIcon.CALL.key -> Icons.Default.Call
        LocalizedIcon.VIDEOCALL.key -> Icons.Default.VideoCall
        LocalizedIcon.MESSAGE.key -> Icons.AutoMirrored.Default.Message
        LocalizedIcon.CHAT.key -> Icons.AutoMirrored.Default.Chat
        LocalizedIcon.NOTIFICATION.key -> Icons.Default.Notifications
        LocalizedIcon.NOTIFICATION_OFF.key -> Icons.Default.NotificationsOff
        LocalizedIcon.DOCUMENT.key -> Icons.Default.Description
        LocalizedIcon.UPLOAD.key -> Icons.Default.CloudUpload
        LocalizedIcon.DOWNLOAD.key -> Icons.Default.CloudDownload
        LocalizedIcon.ATTACHMENT.key -> Icons.Default.Attachment
        LocalizedIcon.PDF.key -> Icons.Default.PictureAsPdf
        LocalizedIcon.IMAGE.key -> Icons.Default.Image
        LocalizedIcon.CAMERA.key -> Icons.Default.CameraAlt
        LocalizedIcon.GALLERY.key -> Icons.Default.PhotoLibrary
        LocalizedIcon.PAYMENT.key -> Icons.Default.Payment
        LocalizedIcon.CREDIT_CARD.key -> Icons.Default.CreditCard
        LocalizedIcon.MONEY.key -> Icons.Default.AttachMoney
        LocalizedIcon.DISCOUNT.key -> Icons.Default.LocalOffer
        LocalizedIcon.FAVORITE.key -> Icons.Default.Favorite
        LocalizedIcon.FAVORITE_OUTLINED.key -> Icons.Outlined.FavoriteBorder
        LocalizedIcon.ADD_TO_CART.key -> Icons.Default.AddShoppingCart
        LocalizedIcon.REMOVE_FROM_CART.key -> Icons.Default.RemoveShoppingCart
        LocalizedIcon.SETTINGS.key -> Icons.Default.Settings
        LocalizedIcon.LANGUAGE.key -> Icons.Default.Language
        LocalizedIcon.THEME.key -> Icons.Default.Palette
        LocalizedIcon.PRIVACY.key -> Icons.Default.Security
        LocalizedIcon.ABOUT.key -> Icons.Default.Info
        LocalizedIcon.HELP.key -> Icons.AutoMirrored.Default.Help
        LocalizedIcon.SUPPORT.key -> Icons.Default.Support
        LocalizedIcon.CONTACT_US.key -> Icons.AutoMirrored.Default.ContactSupport
        LocalizedIcon.WIFI.key -> Icons.Default.Wifi
        LocalizedIcon.WIFI_OFF.key -> Icons.Default.WifiOff
        LocalizedIcon.SYNC.key -> Icons.Default.Sync
        LocalizedIcon.SYNC_PROBLEM.key -> Icons.Default.SyncProblem
        LocalizedIcon.OFFLINE.key -> Icons.Default.CloudOff
        LocalizedIcon.ONLINE.key -> Icons.Default.Cloud
        LocalizedIcon.UPDATE.key -> Icons.Default.Update
        LocalizedIcon.EXPAND.key -> Icons.Default.ExpandMore
        LocalizedIcon.COLLAPSE.key -> Icons.Default.ExpandLess
        LocalizedIcon.NEXT.key -> Icons.AutoMirrored.Default.NavigateNext
        LocalizedIcon.PREVIOUS.key -> Icons.AutoMirrored.Default.NavigateBefore
        LocalizedIcon.FIRST.key -> Icons.Default.FirstPage
        LocalizedIcon.LAST.key -> Icons.AutoMirrored.Default.LastPage
        LocalizedIcon.STAR.key -> Icons.Default.Star
        LocalizedIcon.STAR_OUTLINED.key -> Icons.Outlined.Star
        LocalizedIcon.STAR_HALF.key -> Icons.AutoMirrored.Default.StarHalf
        LocalizedIcon.THUMB_UP.key -> Icons.Default.ThumbUp
        LocalizedIcon.THUMB_DOWN.key -> Icons.Default.ThumbDown
        LocalizedIcon.SYSTEM_ERROR.key -> Icons.Default.Settings
        LocalizedIcon.AUTH_ERROR.key -> Icons.Default.Lock
        LocalizedIcon.USER_ERROR.key -> Icons.Default.Person
        LocalizedIcon.VALIDATION_ERROR.key -> Icons.Default.Warning
        LocalizedIcon.ECOMMERCE_ERROR.key -> Icons.Default.ShoppingCart
        LocalizedIcon.CART_ERROR.key -> Icons.Default.ShoppingCart
        LocalizedIcon.ORDER_ERROR.key -> Icons.Default.Description
        LocalizedIcon.PAYMENT_ERROR.key -> Icons.Default.CreditCard
        else -> Icons.Default.Help
    }
}
