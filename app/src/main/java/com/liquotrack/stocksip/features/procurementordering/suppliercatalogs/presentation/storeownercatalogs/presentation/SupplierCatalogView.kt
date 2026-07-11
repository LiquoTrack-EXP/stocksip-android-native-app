package com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.presentation.storeownercatalogs.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.liquotrack.stocksip.R
import com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.domain.models.Catalog
import com.liquotrack.stocksip.shared.ui.components.TopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierCatalogListScreen(
    supplierId: String,
    onBackClick: () -> Unit,
    onCatalogSelected: (String) -> Unit, // catalogId
    viewModel: SupplierCatalogViewModel = hiltViewModel()
) {
    val supplierInfo by viewModel.supplierInfo.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(supplierId) {
        viewModel.loadSupplierCatalogs(supplierId)
    }

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(id = R.string.supplier_catalogs_title),
                showBackButton = true,
                onNavigationClick = onBackClick
            )
        },
        containerColor = Color(0xFFF8EFEF)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF8B4C5C)
                    )
                }

                error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(id = R.string.error_loading_catalogs),
                            color = Color.Red
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(error ?: "", color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadSupplierCatalogs(supplierId) }) {
                            Text(stringResource(id = R.string.retry_button))
                        }
                    }
                }

                supplierInfo != null -> {
                    val supplier = supplierInfo!!
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            SupplierCatalogHeader(
                                supplierName = supplier.account.business.businessName,
                                supplierEmail = supplier.account.business.businessEmail,
                                catalogCount = supplier.catalogs.size,
                                productCount = supplier.catalogs.sumOf { it.catalogItems.size }
                            )
                        }

                        if (supplier.catalogs.isEmpty()) {
                            item {
                                Text(
                                    stringResource(id = R.string.no_catalogs_available),
                                    color = Color.Gray,
                                    fontSize = 16.sp
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = stringResource(id = R.string.available_catalogs_section_title),
                                    color = Color(0xFF5C1F2E),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            items(
                                items = supplier.catalogs,
                                key = { catalog -> catalog.id }
                            ) { catalog ->
                                SupplierCatalogCard(
                                    catalog = catalog,
                                    onClick = { onCatalogSelected(catalog.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierCatalogHeader(
    supplierName: String,
    supplierEmail: String,
    catalogCount: Int,
    productCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7E7E8)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                supplierName,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                supplierEmail,
                color = Color.Gray,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryPill(text = stringResource(id = R.string.catalogs_available_label, catalogCount))
                SummaryPill(text = stringResource(id = R.string.products_count_label, productCount))
            }
        }
    }
}

@Composable
private fun SupplierCatalogCard(
    catalog: Catalog,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        catalog.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        catalog.description.ifBlank {
                            stringResource(id = R.string.catalog_without_description)
                        },
                        color = Color.Gray,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    stringResource(id = R.string.products_count_label, catalog.catalogItems.size),
                    color = Color(0xFF8B4C5C),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            val previewItems = catalog.catalogItems.take(3)
            if (previewItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    previewItems.forEach { item ->
                        Text(
                            text = item.productName,
                            color = Color(0xFF5C1F2E),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(id = R.string.open_catalog_hint),
                color = Color(0xFF8B4C5C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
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
