package id.my.andrianation.movie.utils

import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import junit.framework.TestCase.assertEquals
import org.junit.Test

class ErrorMapperTest {
    /**
     * Skenario : NoConnectionException
     * Given    : exception NoConnection
     * When     : ErrorMapper.map
     * Then     : ErrorType.NoConnection
     */
    @Test
    fun `maps NoConnectionException`() = assertEquals(ErrorType.NoConnection, ErrorMapper.map(
        NoConnectionException()
    ))

    /**
     * Skenario : InternetUnreachableException
     * Given    : exception Unreachable
     * When     : ErrorMapper.map
     * Then     : ErrorType.InternetUnreachable
     */
    @Test fun `maps InternetUnreachableException`() = assertEquals(ErrorType.InternetUnreachable, ErrorMapper.map(
        InternetUnreachableException()
    ))

    /**
     * Skenario : HttpException
     * Given    : HttpException 503
     * When     : ErrorMapper.map
     * Then     : ErrorType.Http(503)
     */
    @Test fun `maps HttpException`() = assertEquals(ErrorType.Http(503), ErrorMapper.map(httpException(503)))

    /**
     * Skenario : exception lain
     * Given    : IllegalStateException
     * When     : ErrorMapper.map
     * Then     : ErrorType.Unknown
     */
    @Test fun `maps other exceptions to Unknown`() = assertEquals(ErrorType.Unknown, ErrorMapper.map(IllegalStateException()))
}