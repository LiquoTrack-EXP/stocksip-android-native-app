package com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.presentation.storeownercatalogs.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.liquotrack.stocksip.R
import com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.domain.models.Catalog
import com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.domain.models.CatalogItem
import com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.domain.models.SupplierInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogDetailViewScreen(
    catalogId: String,
    onBackClick: () -> Unit,
    onProductClick: (CatalogItem) -> Unit,
    viewModel: CatalogDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(catalogId) {
        viewModel.loadCatalog(catalogId)
    }

    val catalog by viewModel.catalog.collectAsState()
    val supplierInfo by viewModel.supplierInfo.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = catalog?.name ?: stringResource(R.string.catalog_detail_title),
                        color = Color(0xFF4A2B2B),
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color(0xFF4A2B2B)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color(0xFFF8EFEF)
    ) { padding ->
        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF5C1F2E))
            }

            error != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = error ?: stringResource(R.string.error_unknown),
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }

            catalog != null -> CatalogDetailContent(
                catalog = catalog!!,
                supplierInfo = supplierInfo,
                modifier = Modifier.padding(padding),
                onProductClick = onProductClick
            )
        }
    }
}

@Composable
private fun CatalogDetailContent(
    catalog: Catalog,
    supplierInfo: SupplierInfo?,
    modifier: Modifier = Modifier,
    onProductClick: (CatalogItem) -> Unit
) {
    val currencySymbol = stringResource(R.string.currency_symbol)
    val priceNA = stringResource(R.string.price_not_available)
    val gridState = rememberLazyGridState()
    val business = supplierInfo?.account?.business

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            CatalogSummaryCard(
                catalog = catalog,
                supplierName = business?.businessName
                    ?: catalog.ownerAccount.ifEmpty { stringResource(R.string.unknown_supplier) },
                supplierEmail = business?.businessEmail ?: catalog.contactEmail
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.available_products_label),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF5C1F2E)
                )
                Text(
                    stringResource(R.string.products_count_label, catalog.catalogItems.size),
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }

        if (catalog.catalogItems.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.no_products_found), color = Color.Gray)
                }
            }
        } else {
            items(
                items = catalog.catalogItems,
                key = { item -> item.productId }
            ) { item ->
                val formattedPrice = run {
                    val numericPrice =
                        item.unitPrice?.replace("[^0-9.]".toRegex(), "")?.toDoubleOrNull()
                    if (numericPrice != null) "$currencySymbol${"%.2f".format(numericPrice)}"
                    else priceNA
                }

                ProductCard(
                    productName = item.productName,
                    price = formattedPrice,
                    stock = item.availableStock,
                    productImageUrl = item.imageUrl,
                    onProductClick = { onProductClick(item) }
                )
            }
        }
    }
}

@Composable
private fun CatalogSummaryCard(
    catalog: Catalog,
    supplierName: String,
    supplierEmail: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7E7E8)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                catalog.name,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF2F171D),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (catalog.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    catalog.description,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.supplier_label),
                        color = Color(0xFF8B4C5C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        supplierName,
                        color = Color(0xFF2F171D),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        supplierEmail,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                SummaryPill(text = stringResource(R.string.products_count_label, catalog.catalogItems.size))
            }
        }
    }
}

@Composable
private fun ProductCard(
    productName: String,
    price: String,
    stock: Int,
    productImageUrl: String?,
    onProductClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp)
            .clickable(onClick = onProductClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (productImageUrl.isNullOrBlank()) {
                    Text(
                        stringResource(R.string.no_image),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(productImageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = productName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.height(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = productName,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(price, color = Color(0xFF8B4C5C), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                color = Color(0xFFF8EFEF),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    stringResource(R.string.catalog_item_detail_stock_value, stock),
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onProductClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5C1F2E)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            ) {
                Text(
                    stringResource(R.string.view_product_button),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SummaryPill(text: String) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = Color(0xFF8B4C5C),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
