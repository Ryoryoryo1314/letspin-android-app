package imat4045.s20326262.leungchungwailetspin

import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // Clockwise prize mapping rewards based on your slice image layout configuration
    private val awardLabels = arrayOf(
        "Jackpot",   // Index 0 (Top Center - Red)
        "$100",      // Index 1 (Orange)
        "$500",      // Index 2 (Dark Orange)
        "$200",      // Index 3 (Yellow)
        "$400",      // Index 4 (Light Yellow)
        "$200",      // Index 5 (Lime Green)
        "$100",      // Index 6 (Green - Bottom Center)
        "$400",      // Index 7 (Light Blue)
        "$100",      // Index 8 (Grey)
        "$300",      // Index 9 (Dark Blue)
        "$200",      // Index 10 (Indigo)
        "$100"       // Index 11 (Magenta)
    )
    private val numberOfAwards = 12

    // Progressive Accumulation Configuration Settings
    private val baseJackpotAmount = 500
    private var currentJackpotPool = baseJackpotAmount

    // Metrics Tracking Dashboard States
    private var roundCount = 0
    private var bigWinCount = 0
    private val historyList = mutableListOf<String>()

    private var isSpinning = false
    private var cumulativeRotation = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Bind layout views
        val wheelImageView = findViewById<ImageView>(R.id.wheelImageView)
        val btnSpin = findViewById<Button>(R.id.btnSpin)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvRounds = findViewById<TextView>(R.id.tvRounds)
        val tvBigWins = findViewById<TextView>(R.id.tvBigWins)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val tvHistory = findViewById<TextView>(R.id.tvHistory)

        // Sync visual stats panels on launch
        refreshDashboard(tvRounds, tvBigWins)

        btnSpin.setOnClickListener {
            if (isSpinning) return@setOnClickListener
            isSpinning = true

            // Generate winning sector layout outcome index position
            val targetAwardIndex = Random.nextInt(numberOfAwards)

            // 360 degrees / 12 slices = 30 degrees interval per arc section
            val awardDegreeInterval = 360f / numberOfAwards

            // Clockwise Logic: Calculate precise target degrees back to top pointer index
            val targetAngleDegrees = targetAwardIndex * awardDegreeInterval

            // 2880f adds 8 rapid loops so it spins fast and looks exciting before landing
            val spinAnimationDegrees = 2880f + targetAngleDegrees
            val finalRotationDestination = cumulativeRotation + spinAnimationDegrees

            // Fire view property animator thread
            wheelImageView.animate()
                .rotation(finalRotationDestination)
                .setDuration(3000) // Exactly 3 seconds every time
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction {
                    isSpinning = false
                    roundCount++

                    // Keep track of final destination continuously
                    cumulativeRotation = finalRotationDestination

                    val selectedPrizeLabel = awardLabels[targetAwardIndex]
                    val isJackpotWon = (targetAwardIndex == 0)

                    if (isJackpotWon) {
                        bigWinCount++
                        tvResult.text = "🎉 JACKPOT! You won $$currentJackpotPool! 🎉"
                        currentJackpotPool = baseJackpotAmount // Reset back down to base
                    } else {
                        tvResult.text = "You won: $selectedPrizeLabel"
                        currentJackpotPool += 200 // Accumulate an extra $200 on misses
                    }

                    // Keep recent 3 rounds visible in track layout logs
                    historyList.add(selectedPrizeLabel)
                    if (historyList.size > 3) {
                        historyList.removeAt(0)
                    }

                    // Refresh state readouts
                    refreshDashboard(tvRounds, tvBigWins)
                    tvHistory.text = "Recent History: " + historyList.joinToString(" -> ")
                }
                .start()
        }

        // System hard reset link handler
        btnReset.setOnClickListener {
            if (isSpinning) return@setOnClickListener

            roundCount = 0
            bigWinCount = 0
            currentJackpotPool = baseJackpotAmount
            historyList.clear()
            cumulativeRotation = 0f

            wheelImageView.rotation = 0f
            refreshDashboard(tvRounds, tvBigWins)
            tvResult.text = "Tap SPIN to play!"
            tvHistory.text = "History: None"
        }
    }

    private fun refreshDashboard(tvRounds: TextView, tvBigWins: TextView) {
        tvRounds.text = "Rounds: $roundCount"
        tvBigWins.text = "Jackpot Pool: $$currentJackpotPool"
    }
}