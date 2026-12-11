package com.example.amordiario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.RealWeatherData
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CoupleRealWeatherCard(
    myName: String,
    partnerName: String,
    myWeather: RealWeatherData?,
    partnerWeather: RealWeatherData?,
    isLoading: Boolean,
    showCitySearch: Boolean = true,
    onRefreshWeather: () -> Unit,
    onSearchMyCity: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    var cityInput by remember { mutableStateOf("") }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f)),
        border = amorCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = stringResource(R.string.weather_icon_desc),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.weather_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.weather_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            onRefreshWeather()
                        },
                        modifier = Modifier.testTag("refresh_real_weather_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.weather_refresh_desc))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeatherPersonTile(
                    personLabel = stringResource(R.string.weather_person_mine_fmt, myName),
                    weather = myWeather,
                    emptyHint = stringResource(R.string.weather_hint_mine),
                    modifier = Modifier.weight(1f)
                )
                WeatherPersonTile(
                    personLabel = stringResource(R.string.weather_person_partner_fmt, partnerName),
                    weather = partnerWeather,
                    emptyHint = stringResource(R.string.weather_hint_partner),
                    modifier = Modifier.weight(1f)
                )
            }

            if (showCitySearch) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        placeholder = { Text(stringResource(R.string.weather_city_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weather_city_input")
                    )
                    FilledTonalIconButton(
                        onClick = {
                            if (cityInput.isNotBlank()) {
                                playSound(AppSoundEffect.TAP)
                                onSearchMyCity(cityInput.trim())
                                cityInput = ""
                            } else {
                                playSound(AppSoundEffect.ERROR)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("weather_city_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.weather_city_search_desc))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherPersonTile(
    personLabel: String,
    weather: RealWeatherData?,
    emptyHint: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = personLabel,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = AmorMetaSnasmFont,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (weather != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(weather.weatherEmoji, fontSize = 26.sp)
                    Text(
                        text = "${weather.temperatureC.roundToInt()}°C",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = weather.conditionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = weather.cityLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.weather_metrics_fmt,
                        weather.humidityPct,
                        String.format(Locale.US, "%.0f", weather.windKmh)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("🌡️ --°C", style = MaterialTheme.typography.titleMedium, fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                Text(
                    text = emptyHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
