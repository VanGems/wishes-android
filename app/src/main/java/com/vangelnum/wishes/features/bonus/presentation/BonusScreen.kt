package com.vangelnum.wishes.features.bonus.presentation

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.MainActivity
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonCard
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.core.utils.string
import com.vangelnum.wishes.features.bonus.data.model.AdRewardInfo
import com.vangelnum.wishes.features.bonus.data.model.BonusInfo
import com.vangelnum.wishes.features.bonus.data.model.ClaimBonusInfo
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.rewarded.Reward
import com.yandex.mobile.ads.rewarded.RewardedAd
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoader
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun BonusScreen(
    bonusUiState: UiState<BonusInfo>,
    claimBonusUiState: UiState<ClaimBonusInfo>,
    adRewardCooldownUiState: UiState<Long>,
    claimAdRewardUiState: UiState<AdRewardInfo>,
    onClaimBonus: () -> Unit,
    onClaimAdReward: () -> Unit
) {
    when (bonusUiState) {
        is UiState.Error -> ErrorScreen(bonusUiState.message)
        is UiState.Idle -> {}
        is UiState.Loading -> LoadingScreen()
        is UiState.Success -> {
            BonusContent(
                bonusInfo = bonusUiState.data,
                onClaimBonus = onClaimBonus,
                claimBonusUiState = claimBonusUiState,
                adRewardCooldownUiState = adRewardCooldownUiState,
                claimAdRewardUiState = claimAdRewardUiState,
                onClaimAdReward = onClaimAdReward
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BonusContent(
    bonusInfo: BonusInfo,
    onClaimBonus: () -> Unit,
    claimBonusUiState: UiState<ClaimBonusInfo>,
    adRewardCooldownUiState: UiState<Long>,
    claimAdRewardUiState: UiState<AdRewardInfo>,
    onClaimAdReward: () -> Unit
) {
    val isClaimableInitial = bonusInfo.remainingHours == 0 && bonusInfo.remainingMinutes == 0
    var isClaimable by remember { mutableStateOf(isClaimableInitial) }
    val isButtonEnabled = isClaimable && claimBonusUiState !is UiState.Loading
    val context = LocalContext.current

    var remainingTimeInMillis by remember {
        mutableStateOf(
            TimeUnit.HOURS.toMillis(bonusInfo.remainingHours.toLong()) +
                TimeUnit.MINUTES.toMillis(bonusInfo.remainingMinutes.toLong())
        )
    }

    LaunchedEffect(Unit) {
        while (isActive && remainingTimeInMillis > 0) {
            delay(1000)
            remainingTimeInMillis -= 1000
            if (remainingTimeInMillis <= 0) isClaimable = true
        }
        if (remainingTimeInMillis <= 0) isClaimable = true
    }

    LaunchedEffect(claimBonusUiState) {
        when (claimBonusUiState) {
            is UiState.Error -> SnackbarController.sendEvent(SnackbarEvent(claimBonusUiState.message))
            is UiState.Success -> {
                val coinsString = context.getString(R.string.coins)
                SnackbarController.sendEvent(
                    SnackbarEvent(string(context, R.string.bonus_claimed_success, claimBonusUiState.data.coinsAwarded, coinsString))
                )
            }
            else -> {}
        }
    }

    LaunchedEffect(claimAdRewardUiState) {
        when (claimAdRewardUiState) {
            is UiState.Error -> SnackbarController.sendEvent(SnackbarEvent(claimAdRewardUiState.message))
            is UiState.Success -> {
                val coinsString = context.getString(R.string.coins)
                SnackbarController.sendEvent(
                    SnackbarEvent(string(context, R.string.bonus_claimed_success, claimAdRewardUiState.data.coinsAwarded, coinsString))
                )
            }
            else -> {}
        }
    }

    val scope = rememberCoroutineScope()
    var rewardedAd: RewardedAd? by remember { mutableStateOf(null) }
    var rewardedAdLoader: RewardedAdLoader? by remember { mutableStateOf(null) }
    var isLoadingAd by remember { mutableStateOf(false) }
    val isAdAvailable by remember { mutableStateOf(true) }
    val adUnitId = "R-M-15084813-1"

    fun loadRewardedAd() {
        isLoadingAd = true
        rewardedAdLoader = RewardedAdLoader(context).apply {
            setAdLoadListener(object : RewardedAdLoadListener {
                override fun onAdFailedToLoad(error: AdRequestError) {
                    Log.d("YandexAds", "Ошибка загрузки $error")
                    isLoadingAd = false
                    rewardedAd = null
                }
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingAd = false
                    rewardedAd = ad
                }
            })
        }
        rewardedAdLoader?.loadAd(AdRequestConfiguration.Builder(adUnitId).build())
    }

    var adCooldownTimeSeconds by remember { mutableStateOf(0L) }
    var isAdButtonEnabled by remember { mutableStateOf(true) }

    fun showAd() {
        if (!isAdAvailable) {
            scope.launch { SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.ad_not_available_yet))) }
            return
        }
        rewardedAd?.apply {
            setAdEventListener(object : RewardedAdEventListener {
                override fun onAdShown() {}
                override fun onAdFailedToShow(adError: AdError) {
                    rewardedAd?.setAdEventListener(null); rewardedAd = null; loadRewardedAd()
                }
                override fun onAdDismissed() {
                    rewardedAd?.setAdEventListener(null); rewardedAd = null; loadRewardedAd()
                }
                override fun onAdClicked() {}
                override fun onAdImpression(impressionData: ImpressionData?) {}
                override fun onRewarded(reward: Reward) {
                    onClaimAdReward()
                    if (adRewardCooldownUiState is UiState.Success) {
                        adCooldownTimeSeconds = adRewardCooldownUiState.data
                        isAdButtonEnabled = false
                    }
                }
            })
            show(context as MainActivity)
        } ?: run {
            scope.launch { SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.ad_not_loaded))) }
        }
    }

    LaunchedEffect(Unit) { loadRewardedAd() }

    LaunchedEffect(adRewardCooldownUiState) {
        if (adRewardCooldownUiState is UiState.Success) {
            if (adRewardCooldownUiState.data > 0) {
                adCooldownTimeSeconds = adRewardCooldownUiState.data
                isAdButtonEnabled = false
            } else isAdButtonEnabled = true
        } else isAdButtonEnabled = true
    }

    LaunchedEffect(adCooldownTimeSeconds) {
        if (adCooldownTimeSeconds > 0) {
            isAdButtonEnabled = false
            while (isActive && adCooldownTimeSeconds > 0) {
                delay(1000)
                adCooldownTimeSeconds--
            }
            if (adCooldownTimeSeconds <= 0) isAdButtonEnabled = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 24.dp, fillColor = CrayonSun, rotationDegrees = -14f, seed = 7)
            Text(
                text = stringResource(R.string.daily_bonus_streak),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 19,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 20.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 11)
        }
        Spacer(modifier = Modifier.height(20.dp))

        StreakRow(currentStreak = bonusInfo.currentStreak)

        Spacer(modifier = Modifier.height(24.dp))

        CrayonCard(
            modifier = Modifier.fillMaxWidth(),
            fillColor = CrayonSky.copy(alpha = 0.30f),
            shadow = PencilDark.copy(alpha = 0.45f),
            seed = 87,
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.next_bonus, bonusInfo.nextBonusCoins, ""),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PencilDark
                    )
                    Image(
                        painter = painterResource(R.drawable.coin),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                val currentRemainingHours = TimeUnit.MILLISECONDS.toHours(remainingTimeInMillis)
                val currentRemainingMinutes = TimeUnit.MILLISECONDS.toMinutes(remainingTimeInMillis) % 60

                val timeRemainingText = remember(remainingTimeInMillis, isClaimable) {
                    when {
                        isClaimable -> string(context, R.string.bonus_ready_to_claim)
                        currentRemainingHours > 0 -> string(context, R.string.claim_in_hours_minutes, currentRemainingHours, currentRemainingMinutes)
                        else -> string(context, R.string.claim_in_minutes, currentRemainingMinutes)
                    }
                }
                Text(
                    text = timeRemainingText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isClaimable) CrayonCoral else PencilSoft,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        CrayonButton(
            onClick = onClaimBonus,
            enabled = isButtonEnabled,
            modifier = Modifier.fillMaxWidth(),
            fillColor = if (isClaimable) CrayonCoral else CrayonSky.copy(alpha = 0.5f),
            seed = 131
        ) {
            if (claimBonusUiState is UiState.Loading) {
                SmallLoadingIndicator()
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrayonSparkle(size = 18.dp, color = CrayonSun)
                    Text(
                        stringResource(R.string.claim_reward),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = PencilDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (adRewardCooldownUiState is UiState.Success) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CrayonButton(
                    onClick = {
                        if (!isLoadingAd && isAdButtonEnabled) showAd()
                        else if (!isAdButtonEnabled) {
                            scope.launch { SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.ad_not_available_yet))) }
                        } else {
                            scope.launch { SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.ad_loading_wait))) }
                        }
                    },
                    enabled = isAdButtonEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    fillColor = if (isAdButtonEnabled) CrayonMint else CrayonMint.copy(alpha = 0.4f),
                    seed = 167
                ) {
                    if (isLoadingAd) {
                        Text(
                            stringResource(R.string.loading),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = PencilDark
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                stringResource(R.string.watch_ad_and_get_reward),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = PencilDark
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            CoinChip("+10")
                        }
                    }
                }
                if (adCooldownTimeSeconds > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.ad_available_in, adCooldownTimeSeconds),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = PencilSoft,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreakRow(currentStreak: Int) {
    val maxStreak = 10
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(maxStreak) { index ->
            val dayNumber = index + 1
            val isFilled = dayNumber <= currentStreak % maxStreak ||
                (currentStreak > 0 && currentStreak % maxStreak == 0 && dayNumber == maxStreak)
            val color = CrayonPalette.pick(dayNumber * 11 + 7)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = if (isFilled) 3.dp else 2.dp,
                        cornerRadius = 22.dp,
                        fill = if (isFilled) color.copy(alpha = 0.85f) else PaperWhite,
                        seed = dayNumber * 7,
                        wobbleAmount = 3.5f,
                        shadow = if (isFilled) PencilDark.copy(alpha = 0.6f) else null,
                        shadowOffset = 3.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$dayNumber",
                    color = if (isFilled) PencilDark else PencilSoft,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }
    }
}

@Composable
private fun CoinChip(text: String, color: Color = PaperWhite) {
    Row(
        modifier = Modifier
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.dp,
                cornerRadius = 18.dp,
                fill = color,
                seed = 211,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.45f),
                shadowOffset = 2.5.dp
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text,
            color = PencilDark,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
        )
        Image(
            painter = painterResource(R.drawable.coin),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}
