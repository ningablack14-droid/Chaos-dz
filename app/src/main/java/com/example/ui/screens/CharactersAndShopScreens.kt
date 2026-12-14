package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersistentUserState
import com.example.i18n.AppStrings
import com.example.model.ChaosCatalog
import com.example.model.Language
import com.example.model.PlayerSetup
import com.example.model.ShopCategory
import com.example.ui.components.CharacterAvatarCanvas
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.NightAlgiers
import com.example.ui.theme.NightCard
import kotlinx.coroutines.launch

@Composable
fun CharacterCustomizerScreen(
    state: PersistentUserState,
    onUpdatePlayer: (PlayerSetup) -> Unit,
    onUnlockCharacter: (String, Int, (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    var selectedPlayerIdx by remember { mutableIntStateOf(0) }
    val activePlayer = state.playerSetups[selectedPlayerIdx]
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "char_preview")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 62.83f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
        label = "char_anim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopScreenBar(
                title = AppStrings.characters(lang),
                onBack = onBack,
                trailing = { CoinsPill(state.coins) }
            )

            // Player selector tabs (P1..P4)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.playerSetups.forEach { p ->
                    val isSel = p.index == selectedPlayerIdx
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedPlayerIdx = p.index },
                        label = { Text("P${p.index + 1}: ${p.name.take(7)}", fontWeight = FontWeight.Bold, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = p.color,
                            selectedLabelColor = Color.White,
                            containerColor = NightCard,
                            labelColor = Color(0xFFCBD5E1)
                        )
                    )
                }
            }

            // Live Preview Stage
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterAvatarCanvas(setup = activePlayer, size = 86.dp, animTime = animTime)
                    Spacer(Modifier.width(14.dp))
                    val curChar = ChaosCatalog.characters.firstOrNull { it.id == activePlayer.characterId }
                    Column {
                        Text(
                            text = activePlayer.name,
                            style = MaterialTheme.typography.titleLarge.copy(color = activePlayer.color, fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = curChar?.localizedName(lang) ?: "",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                        Text(
                            text = curChar?.city ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(color = DzGold)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // 22 Algerian Characters Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(148.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ChaosCatalog.characters) { ch ->
                    val unlocked = ch.id in state.unlockedCharIds || ch.unlockPrice == 0
                    val isEquipped = activePlayer.characterId == ch.id
                    val previewSetup = activePlayer.copy(
                        characterId = ch.id,
                        outfitId = ch.defaultOutfitId,
                        hatId = ch.defaultHatId,
                        glassesId = ch.defaultGlassesId
                    )
                    Card(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (isEquipped) 2.5.dp else 1.dp,
                                color = if (isEquipped) activePlayer.color else Color(0xFF2D3F58),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                if (unlocked) {
                                    onUpdatePlayer(
                                        activePlayer.copy(
                                            characterId = ch.id,
                                            outfitId = ch.defaultOutfitId,
                                            hatId = ch.defaultHatId,
                                            glassesId = ch.defaultGlassesId
                                        )
                                    )
                                } else {
                                    onUnlockCharacter(ch.id, ch.unlockPrice) { ok ->
                                        if (ok) {
                                            onUpdatePlayer(
                                                activePlayer.copy(
                                                    characterId = ch.id,
                                                    outfitId = ch.defaultOutfitId,
                                                    hatId = ch.defaultHatId,
                                                    glassesId = ch.defaultGlassesId
                                                )
                                            )
                                        } else {
                                            scope.launch { snackbar.showSnackbar(AppStrings.notEnoughCoins(lang)) }
                                        }
                                    }
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = NightCard)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                CharacterAvatarCanvas(setup = previewSetup, size = 72.dp, animTime = animTime, showRing = false)
                                if (!unlocked) {
                                    Surface(color = Color.Black.copy(alpha = 0.7f), shape = CircleShape) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = DzGold, modifier = Modifier.padding(4.dp).size(16.dp))
                                    }
                                }
                            }
                            Text(
                                text = ch.localizedName(lang),
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ch.city,
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8), fontSize = 11.sp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                color = when {
                                    isEquipped -> activePlayer.color
                                    unlocked -> DzEmeraldBright.copy(alpha = 0.2f)
                                    else -> DzGold.copy(alpha = 0.2f)
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = when {
                                        isEquipped -> AppStrings.equipped(lang)
                                        unlocked -> AppStrings.equip(lang)
                                        else -> "${ch.unlockPrice} DZ"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (isEquipped) Color.White else if (unlocked) DzEmeraldBright else DzGold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun ShopScreen(
    state: PersistentUserState,
    onUpdatePlayer: (PlayerSetup) -> Unit,
    onBuyItem: (String, Int, (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    var selectedPlayerIdx by remember { mutableIntStateOf(0) }
    var selectedCategoryIdx by remember { mutableIntStateOf(0) }
    val categories = listOf(ShopCategory.OUTFIT, ShopCategory.HAT, ShopCategory.GLASSES, ShopCategory.DANCE)
    val activeCategory = categories[selectedCategoryIdx]
    val activePlayer = state.playerSetups[selectedPlayerIdx]
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopScreenBar(
                title = AppStrings.shop(lang),
                onBack = onBack,
                trailing = { CoinsPill(state.coins) }
            )

            // Player P1..P4 selector
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.playerSetups.forEach { p ->
                    FilterChip(
                        selected = p.index == selectedPlayerIdx,
                        onClick = { selectedPlayerIdx = p.index },
                        label = { Text("P${p.index + 1}", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = p.color,
                            selectedLabelColor = Color.White,
                            containerColor = NightCard,
                            labelColor = Color(0xFFCBD5E1)
                        )
                    )
                }
            }

            // Category tabs
            ScrollableTabRow(
                selectedTabIndex = selectedCategoryIdx,
                containerColor = Color(0xFF152238),
                contentColor = DzGold,
                edgePadding = 12.dp
            ) {
                categories.forEachIndexed { idx, cat ->
                    val label = when (cat) {
                        ShopCategory.OUTFIT -> if (lang == Language.AR) "ملابس" else if (lang == Language.FR) "Tenues" else "Outfits"
                        ShopCategory.HAT -> if (lang == Language.AR) "قبعات" else if (lang == Language.FR) "Chapeaux" else "Hats"
                        ShopCategory.GLASSES -> if (lang == Language.AR) "نظارات" else if (lang == Language.FR) "Lunettes" else "Glasses"
                        ShopCategory.DANCE -> if (lang == Language.AR) "رقصات" else if (lang == Language.FR) "Danses" else "Dances"
                        else -> ""
                    }
                    Tab(
                        selected = selectedCategoryIdx == idx,
                        onClick = { selectedCategoryIdx = idx },
                        text = { Text(label, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            val filtered = ChaosCatalog.shopItems.filter { it.category == activeCategory }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(155.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { item ->
                    val unlocked = item.id in state.unlockedItemIds || item.price == 0
                    val isEquipped = when (item.category) {
                        ShopCategory.OUTFIT -> activePlayer.outfitId == item.id
                        ShopCategory.HAT -> activePlayer.hatId == item.id
                        ShopCategory.GLASSES -> activePlayer.glassesId == item.id
                        ShopCategory.DANCE -> activePlayer.danceId == item.id
                        else -> false
                    }
                    val preview = when (item.category) {
                        ShopCategory.OUTFIT -> activePlayer.copy(outfitId = item.id)
                        ShopCategory.HAT -> activePlayer.copy(hatId = item.id)
                        ShopCategory.GLASSES -> activePlayer.copy(glassesId = item.id)
                        ShopCategory.DANCE -> activePlayer.copy(danceId = item.id)
                        else -> activePlayer
                    }

                    fun applyEquip() {
                        onUpdatePlayer(preview)
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NightCard),
                        modifier = Modifier.border(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) DzEmeraldBright else Color(0xFF2D3F58),
                            shape = RoundedCornerShape(18.dp)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CharacterAvatarCanvas(setup = preview, size = 70.dp, isDancing = true, showRing = false)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.localizedName(lang),
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    if (unlocked) {
                                        applyEquip()
                                    } else {
                                        onBuyItem(item.id, item.price) { ok ->
                                            if (ok) applyEquip()
                                            else scope.launch { snackbar.showSnackbar(AppStrings.notEnoughCoins(lang)) }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isEquipped -> DzEmeraldBright
                                        unlocked -> Color(0xFF293B57)
                                        else -> DzGold
                                    }
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            ) {
                                Text(
                                    text = when {
                                        isEquipped -> AppStrings.equipped(lang)
                                        unlocked -> AppStrings.equip(lang)
                                        else -> AppStrings.buy(lang, item.price)
                                    },
                                    color = if (!unlocked) Color(0xFF1F1600) else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun CoinsPill(coins: Int) {
    Surface(
        color = Color(0xFF102033),
        shape = CircleShape,
        modifier = Modifier.border(1.dp, DzGold, CircleShape)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = "Coins", tint = DzGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("$coins", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
