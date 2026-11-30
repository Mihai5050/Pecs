package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.BursIqRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BursIqRepositoryTest {

    @Test
    fun `account creation login signout and persistence flow works locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BursIqRepository(context)

        assertNull(repo.activeUserIdFlow.first())

        val regResult = repo.registerAccount(
            displayName = "Andrei Investor",
            email = "andrei@bursiq.ro",
            password = "parola123"
        )
        assertTrue(regResult.isSuccess)
        val uid = regResult.getOrThrow()
        assertEquals(uid, repo.activeUserIdFlow.first())

        val duplicateResult = repo.registerAccount(
            displayName = "Alt Cont",
            email = "ANDREI@bursiq.ro",
            password = "parola456"
        )
        assertTrue(duplicateResult.isFailure)

        val profile = repo.observeUserProfile(uid).first { it != null }
        assertNotNull(profile)
        assertEquals("Andrei Investor", profile!!.displayName)
        assertEquals(50L, profile.xp)

        val videoRes = repo.completeVideoLesson(uid, profile, "vid_compound", 80L)
        assertTrue(videoRes.isSuccess)
        val updatedProfile = repo.observeUserProfile(uid).first { it != null && it.xp == 130L }
        assertTrue(updatedProfile!!.completedVideoIds.contains("vid_compound"))

        repo.signOut()
        assertNull(repo.activeUserIdFlow.first())

        val badLogin = repo.signInAccount("andrei@bursiq.ro", "gresit")
        assertTrue(badLogin.isFailure)

        val goodLogin = repo.signInAccount("andrei@bursiq.ro", "parola123")
        assertTrue(goodLogin.isSuccess)
        assertEquals(uid, repo.activeUserIdFlow.first())
    }
}
