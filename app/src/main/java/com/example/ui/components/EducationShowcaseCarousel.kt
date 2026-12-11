package com.example.ui.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay

data class EducationSlideItem(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val buttonText: String,
    val drawableRes: Int,
    val targetDestination: String // e.g. "library", "notes", "classes", "exams"
)

@Composable
fun EducationShowcaseCarousel(
    onSlideAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = remember {
        listOf(
            EducationSlideItem(
                id = "slide_library",
                badge = "Digital Library 2026–27",
                title = "Free Official Textbooks & Reading",
                subtitle = "Read NCERT, PSEB, and State Board books with internal reader & PDF downloads.",
                buttonText = "Explore Books",
                drawableRes = R.drawable.img_banner_education_1796743951517,
                targetDestination = "library"
            ),
            EducationSlideItem(
                id = "slide_tools",
                badge = "Science & Math Lab",
                title = "Formulas, Tools & Visual Lessons",
                subtitle = "Animated one-shot classes, experiment walkthroughs, and step-by-step solutions.",
                buttonText = "Study Notes",
                drawableRes = R.drawable.img_banner_tools_1796743950381,
                targetDestination = "notes"
            ),
            EducationSlideItem(
                id = "slide_kids",
                badge = "Bal Kavita & Rhymes",
                title = "Titli Udi, Stories & Poem Classes",
                subtitle = "Joyful rhymes, English vocabulary helper, and foundational stories for young learners.",
                buttonText = "Poems & Rhymes",
                drawableRes = R.drawable.img_nexus_header,
                targetDestination = "classes"
            ),
            EducationSlideItem(
                id = "slide_exams",
                badge = "Exam Preparation Hub",
                title = "CBSE & State Board Sample Papers",
                subtitle = "High-scoring blueprints, previous year question papers (PYQs), and answer writing secrets.",
                buttonText = "Exam Papers",
                drawableRes = R.drawable.img_banner_govt_1796743950319,
                targetDestination = "exams"
            )
        )
    }

    val totalSlides = slides.size
    val virtualPageCount = totalSlides * 400
    val startPage = (virtualPageCount / 2) - ((virtualPageCount / 2) % totalSlides)
    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { virtualPageCount }
    )
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    // Smooth Auto-sliding effect (every 4.5 seconds)
    LaunchedEffect(isDragged) {
        while (true) {
            delay(4500L)
            if (!isDragged) {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage + 1,
                    animationSpec = tween(700)
                )
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(22.dp))
                .testTag("edu_showcase_carousel")
        ) { page ->
            val slide = slides[page % totalSlides]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onSlideAction(slide.targetDestination) }
            ) {
                // Background visual asset
                Image(
                    painter = painterResource(id = slide.drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.38f)
                )

                // High-contrast gradient overlay for readability
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99050914),
                                    Color(0xEE080D1A)
                                )
                            )
                        )
                )

                // Slide Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = OfficialGoldBg,
                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = slide.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OfficialGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onSlideAction(slide.targetDestination) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = slide.buttonText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Text(
                            text = "Swipe for more ➔",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Carousel Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.indices.forEach { index ->
                val isSelected = (pagerState.currentPage % totalSlides) == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(5.dp)
                        .width(if (isSelected) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) ElectricCyan else MidnightBorder)
                )
            }
        }
    }
}
