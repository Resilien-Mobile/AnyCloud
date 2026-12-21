package com.baidaidai.anycloud.ui.layout.things

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.screen.things.PurchaseScreen
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import com.baidaidai.anycloud.ui.theme.getTopAppBarIconButtonColors

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PurchaseLayout(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    AnyCloudTheme {
        Scaffold(
            modifier = modifier,
            topBar = {
                LargeFlexibleTopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            colors = getTopAppBarIconButtonColors()
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.material_symbols_arrow_back),
                                contentDescription = stringResource(id = R.string.purchase_screen_back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(id = R.string.purchase_screen_title),
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                )
            }
        ) { innerPadding ->
            PurchaseScreen(
                contentPadding = innerPadding,
                onPurchaseClick = {}
            )
        }
    }

}
