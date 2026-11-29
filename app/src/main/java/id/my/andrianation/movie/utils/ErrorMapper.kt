package id.my.andrianation.movie.utils

import android.content.Context
import id.my.andrianation.movie.R
import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import retrofit2.HttpException

sealed interface ErrorType {
    data object NoConnection : ErrorType
    data object InternetUnreachable : ErrorType
    data class Http(val code: Int) : ErrorType
    data object Unknown : ErrorType
}

object ErrorMapper {
    fun map(t: Throwable): ErrorType = when (t) {
        is NoConnectionException -> ErrorType.NoConnection
        is InternetUnreachableException -> ErrorType.InternetUnreachable
        is HttpException -> ErrorType.Http(t.code())
        else -> ErrorType.Unknown
    }
}

fun ErrorType.message(context: Context): String = when (this) {
    ErrorType.NoConnection -> context.getString(R.string.error_no_connection)
    ErrorType.InternetUnreachable -> context.getString(R.string.error_unreachable)
    is ErrorType.Http -> context.getString(R.string.error_http, code)
    ErrorType.Unknown -> context.getString(R.string.error_unknown)
}