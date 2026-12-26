package x9.phantom

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class X9IdentityRobolectricTest {

    @Test
    fun `app identity matches requested name and developer`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("X9 calculator", context.getString(R.string.app_name))
        assertEquals("X9 RABBI", context.getString(R.string.developer_name))
        assertEquals("x9.phantom", BuildConfig.APPLICATION_ID)
    }
}
