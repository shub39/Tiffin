package shub39.tiffin.ui.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import shub39.tiffin.data.BillingDateFormatter
import shub39.tiffin.data.model.TrialPricing
import shub39.tiffin.mvi.PaywallPhase
import shub39.tiffin.ui.theme.TiffinTheme

@Composable
fun PaywallScreen(
    planStartsAt: Long,
    phase: PaywallPhase,
    onDismiss: () -> Unit,
    onPay: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val planDate = remember(planStartsAt) { BillingDateFormatter.format(planStartsAt) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(
                    onClick = onDismiss,
                    enabled = phase !is PaywallPhase.Processing,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (phase) {
                is PaywallPhase.Completed -> CompletedContent(
                    planDate = planDate,
                    onContinue = onContinue,
                )
                PaywallPhase.Processing, PaywallPhase.Offer -> OfferContent(
                    planDate = planDate,
                    isProcessing = phase is PaywallPhase.Processing,
                    onPay = onPay,
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OfferContent(
    planDate: String,
    isProcessing: Boolean,
    onPay: () -> Unit,
    onDismiss: () -> Unit,
) {
    val heroShape = MaterialShapes.Cookie12Sided.toShape()

    Spacer(Modifier.height(4.dp))
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(heroShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "₹${TrialPricing.TRIAL_PRICE_INR}",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
    Spacer(Modifier.height(20.dp))
    Text(
        text = "Try Tiffin for ₹1",
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    Text(
        text = "Unlock the weekly menu and delivery slots at every home kitchen.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 8.dp),
    )
    Spacer(Modifier.height(22.dp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            PriceTimelineRow(
                whenLabel = "Today",
                priceLabel = "₹${TrialPricing.TRIAL_PRICE_INR}",
                detail = "Charged right now to start your 24-hour trial.",
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            PriceTimelineRow(
                whenLabel = planDate,
                priceLabel = "₹${TrialPricing.MONTHLY_PRICE_INR} / month",
                detail = "Starts automatically, 24 hours later.",
            )
        }
    }

    Spacer(Modifier.height(18.dp))
    Text(
        text = "₹1 is charged right now, and ₹249 is charged on $planDate — 24 hours later. " +
            "After that, ₹249 is charged every month until you cancel.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(18.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BenefitRow("Weekly menu for all 12 kitchens")
        BenefitRow("Lunch and dinner delivery slots")
        BenefitRow("Home-cooked tiffins, delivered daily")
    }

    Spacer(Modifier.height(24.dp))
    Button(
        onClick = onPay,
        enabled = !isProcessing,
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.LargeContainerHeight),
        shape = MaterialTheme.shapes.large,
    ) {
        if (isProcessing) {
            LoadingIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Charging ₹1…",
                style = MaterialTheme.typography.titleMedium,
            )
        } else {
            Text(
                text = "Pay ₹1 and start trial",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
    TextButton(
        onClick = onDismiss,
        enabled = !isProcessing,
        modifier = Modifier.padding(top = 4.dp, bottom = 28.dp),
    ) {
        Text("Not now")
    }
}

@Composable
private fun PriceTimelineRow(
    whenLabel: String,
    priceLabel: String,
    detail: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = whenLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CompletedContent(
    planDate: String,
    onContinue: () -> Unit,
) {
    val successShape = MaterialShapes.Cookie12Sided.toShape()

    Spacer(Modifier.height(24.dp))
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(successShape)
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(52.dp),
        )
    }
    Spacer(Modifier.height(20.dp))
    Text(
        text = "You're in!",
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    Text(
        text = "₹1 charged. Your ₹249/month plan starts on $planDate — 24 hours from now. " +
            "It activates automatically and you won't be charged anything else until then.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 10.dp),
    )
    Spacer(Modifier.height(18.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Weekly menus and delivery slots are unlocked",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Head back to any kitchen to see what's cooking this week and pick a delivery slot.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
    Spacer(Modifier.height(24.dp))
    Button(
        onClick = onContinue,
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.LargeContainerHeight),
        shape = MaterialTheme.shapes.large,
    ) {
        Text(
            text = "Continue",
            style = MaterialTheme.typography.titleMedium,
        )
    }
    Spacer(Modifier.height(28.dp))
}

@Preview(showBackground = true, name = "Paywall – Offer")
@Composable
private fun PaywallOfferPreview() {
    TiffinTheme {
        PaywallScreen(
            planStartsAt = 1_780_086_400_000L,
            phase = PaywallPhase.Offer,
            onDismiss = {},
            onPay = {},
            onContinue = {},
        )
    }
}

@Preview(showBackground = true, name = "Paywall – Processing")
@Composable
private fun PaywallProcessingPreview() {
    TiffinTheme {
        PaywallScreen(
            planStartsAt = 1_780_086_400_000L,
            phase = PaywallPhase.Processing,
            onDismiss = {},
            onPay = {},
            onContinue = {},
        )
    }
}

@Preview(showBackground = true, name = "Paywall – Completed")
@Composable
private fun PaywallCompletedPreview() {
    TiffinTheme {
        PaywallScreen(
            planStartsAt = 1_780_086_400_000L,
            phase = PaywallPhase.Completed(planStartsAt = 1_780_086_400_000L),
            onDismiss = {},
            onPay = {},
            onContinue = {},
        )
    }
}
