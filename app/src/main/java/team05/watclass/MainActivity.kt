package team05.watclass

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Menu
import android.view.MenuItem
import android.view.WindowInsetsController
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.auth.FirebaseAuth
import team05.watclass.databinding.ActivityMainBinding
import team05.watclass.ui.notifications.NotificationViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var notificationViewModel: NotificationViewModel
    private var menu: Menu? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermission()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val factory = NotificationViewModel.Factory(applicationContext)
        notificationViewModel = ViewModelProvider(this, factory).get(NotificationViewModel::class.java)

        notificationViewModel.notificationCount.observe(this) { count ->
            updateNotificationIcon(count)
        }

        notificationViewModel.checkUpcomingEvents()

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_main) as? NavHostFragment
                ?: throw IllegalStateException("NavHostFragment not found!")

        navController = navHostFragment.navController

        // top-level destinations (except login)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_calendar,
                R.id.navigation_profile
            )
        )

        // set status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.decorView.windowInsetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }


        // enable action bar
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    navController.popBackStack(R.id.navigation_home, false)
                    navController.navigate(R.id.navigation_home)
                    true
                }
                R.id.navigation_calendar -> {
                    if (navController.currentDestination?.id != R.id.navigation_calendar) {
                        navController.navigate(R.id.navigation_calendar)
                    }
                    true
                }
                R.id.navigation_profile -> {
                    if (navController.currentDestination?.id != R.id.navigation_profile) {
                        navController.navigate(R.id.navigation_profile)
                    }
                    true
                }
                else -> false
            }
        }

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (intent.getBooleanExtra("FROM_NOTIFICATION", false)) {
            if (currentUser != null) {
                navController.navigate(R.id.navigation_notifications)
            }
        } else {
            if (currentUser == null) {
                navController.navigate(R.id.navigation_login)
            }
        }

        // show/hide action bar and bottom nav based on the destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.navigation_login -> {
                    // hide both action bar and nav on Login Page
                    supportActionBar?.hide()
                    navView.visibility = View.GONE

                }
                R.id.navigation_signup -> {
                    // show action bar, but Hide nav on SignUp Page
                    supportActionBar?.show()
                    navView.visibility = View.GONE
                }
                else -> {
                    // both action bar & nav for all other
                    supportActionBar?.show()
                    navView.visibility = View.VISIBLE
                }
            }
        }
    }

    // Handle Action Bar Back Arrow Click
    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.top_app_bar_menu, menu)
        this.menu = menu

        notificationViewModel.notificationCount.value?.let { count ->
            updateNotificationIcon(count)
        }

        return true
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1
                )
            }
        }
    }

    private fun updateNotificationIcon(count: Int) {
        val menuItem = menu?.findItem(R.id.action_notifications)
        menuItem?.icon = if (count > 0) {
            ContextCompat.getDrawable(this, R.drawable.bell_badge)
        } else {
            ContextCompat.getDrawable(this, R.drawable.ic_notifications_black_24dp)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_notifications -> {
                // Handle notification click (e.g., navigate to NotificationsFragment)
                navController.navigate(R.id.navigation_notifications)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
