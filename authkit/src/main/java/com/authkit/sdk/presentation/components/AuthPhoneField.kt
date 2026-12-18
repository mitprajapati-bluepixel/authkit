package com.authkit.sdk.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.api.model.CountryCode
import com.authkit.sdk.api.model.DefaultCountryCodes
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Phone number input field with a built-in country dial-code selector.
 */
@Composable
fun AuthPhoneField(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    selectedCountry: CountryCode,
    onCountrySelected: (CountryCode) -> Unit,
    config: TextFieldConfig,
    modifier: Modifier = Modifier,
    countryCodes: List<CountryCode> = DefaultCountryCodes.all,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val theme = LocalAuthTheme.current
    var menuExpanded by remember { mutableStateOf(false) }

    val phoneFieldConfig = config.copy(
        keyboardType = KeyboardType.Phone,
        leadingIcon = {
            Box {
                Row(
                    modifier = Modifier
                        .clickable(enabled = config.enabled) { menuExpanded = true }
                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedCountry.flagEmoji} ${selectedCountry.dialCode}",
                        style = theme.typography.body,
                        color = theme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = stringResource(R.string.authkit_select_country),
                        tint = theme.colors.secondaryText
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    countryCodes.forEach { country ->
                        DropdownMenuItem(
                            text = {
                                Text("${country.flagEmoji} ${country.name} (${country.dialCode})")
                            },
                            onClick = {
                                menuExpanded = false
                                onCountrySelected(country)
                            }
                        )
                    }
                }
            }
        }
    )

    AuthTextField(
        value = phoneNumber,
        onValueChange = { raw ->
            // Allow digits, spaces, hyphens, and parentheses
            onPhoneNumberChange(raw.filter { it.isDigit() || it == ' ' || it == '-' || it == '(' || it == ')' })
        },
        config = phoneFieldConfig,
        modifier = modifier,
        defaultLabel = stringResource(R.string.authkit_default_phone_label),
        defaultPlaceholder = stringResource(R.string.authkit_default_phone_placeholder),
        errorMessage = errorMessage,
        imeAction = imeAction,
        keyboardActions = keyboardActions,
        onFocusChanged = onFocusChanged
    )
}
