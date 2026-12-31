package shub39.tiffin.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import shub39.tiffin.data.BillingDateFormatter
import shub39.tiffin.data.model.DailyMenu
import shub39.tiffin.data.model.Kitchen
import shub39.tiffin.data.model.SubscriptionStatus
import shub39.tiffin.mvi.TiffinUiState
import shub39.tiffin.ui.components.DietBadge
import shub39.tiffin.ui.components.LockedSectionCard
import shub39.tiffin.ui.components.RatingBadge
import shub39.tiffin.ui.components.SectionHeader
import shub39.tiffin.ui.previewHomeState
import shub39.tiffin.ui.previewKitchens
import shub39.tiffin.ui.theme.TiffinTheme

@Composable
fun DetailScreen(
    kitchenId: String,
    state: TiffinUiState,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val kitchen = state.kitchenById(kitchenId)
    val isPaid = state.subscription.isPaid

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = kitchen?.name ?: "Kitchen",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        bottomBar = {
            if (kitchen != null && !isPaid) {
                SubscribeBar(onSubscribe = onSubscribe)
            }
        },
    ) { innerPadding ->
        if (kitchen == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "This kitchen is no longer available.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            DetailContent(
                kitchen = kitchen,
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }
}

@Composable
private fun DetailContent(
    kitchen: Kitchen,
    state: TiffinUiState,
    modifier: Modifier = Modifier,
) {
    val isPaid = state.subscription.isPaid
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "hero") { HeroCard(kitchen) }

        if (isPaid) {
            item(key = "subscription") { SubscriptionBanner(state.subscription) }
        }

        item(key = "menu-header") {
            SectionHeader(
                title = "Weekly menu",
                subtitle = if (isPaid) {
                    "What ${kitchen.name} is cooking this week"
                } else {
                    null
                },
            )
        }
        if (isPaid) {
            items(kitchen.weeklyMenu, key = { it.day }) { day ->
                MenuDayCard(menu = day)
            }
        } else {
            item(key = "menu-locked") {
                LockedSectionCard(
                    title = "Weekly menu is locked",
                    message = "Start the ₹1 trial to see what this kitchen cooks every day.",
                )
            }
        }

        item(key = "slots-header") { SectionHeader(title = "Delivery slots") }
        if (isPaid) {
            item(key = "slots") { DeliverySlotsCard(slots = kitchen.deliverySlots) }
        } else {
            item(key = "slots-locked") {
                LockedSectionCard(
                    title = "Delivery slots are locked",
                    message = "Subscribe to pick a lunch or dinner window that suits your day.",
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroCard(kitchen: Kitchen) {
    val avatarShape = MaterialShapes.Cookie12Sided.toShape()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(avatarShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = kitchen.initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kitchen.name,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = kitchen.cuisine,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = kitchen.description,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RatingBadge(rating = kitchen.rating)
                DietBadge(isVeg = kitchen.isVeg)
                Text(
                    text = "₹${kitchen.pricePerTiffin} / tiffin",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun SubscriptionBanner(subscription: SubscriptionStatus) {
    val title: String
    val detail: String
    when (subscription) {
        is SubscriptionStatus.Trial -> {
            title = "Trial active"
            detail = "Your ₹1 trial started on ${BillingDateFormatter.format(subscription.startsAt)}. " +
                "The ₹249/month plan starts automatically on ${BillingDateFormatter.format(subscription.planStartsAt)}."
        }
        is SubscriptionStatus.Active -> {
            title = "Plan active · ₹249/month"
            detail = "Your monthly plan started on ${BillingDateFormatter.format(subscription.planStartsAt)} " +
                "and renews every month."
        }
        SubscriptionStatus.Free -> return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun MenuDayCard(menu: DailyMenu) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = menu.day,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = menu.dishes.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun DeliverySlotsCard(slots: List<String>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            slots.forEach { slot ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(text = slot, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubscribeBar(onSubscribe: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Button(
                onClick = onSubscribe,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ButtonDefaults.LargeContainerHeight),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(
                    text = "Subscribe — ₹1 today",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = "Then ₹249/month after 24 hours. Cancel anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Detail – Free (locked)")
@Composable
private fun DetailFreePreview() {
    TiffinTheme {
        DetailScreen(
            kitchenId = "aai-kitchen",
            state = previewHomeState,
            onBack = {},
            onSubscribe = {},
        )
    }
}

@Preview(showBackground = true, name = "Detail – Trial active (unlocked)")
@Composable
private fun DetailTrialPreview() {
    TiffinTheme {
        DetailScreen(
            kitchenId = "aai-kitchen",
            state = previewHomeState.copy(
                kitchens = previewKitchens,
                subscription = SubscriptionStatus.Trial(
                    startsAt = 1_780_000_000_000L,
                    planStartsAt = 1_780_086_400_000L,
                ),
            ),
            onBack = {},
            onSubscribe = {},
        )
    }
}
