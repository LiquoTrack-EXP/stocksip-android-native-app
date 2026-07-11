package com.liquotrack.stocksip.features.procurementordering.suppliercatalogs.presentation.storeownercatalogs.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import com.liquotrack.stocksip.features.authentication.login.presentation.login.LoginViewModel
import com.liquotrack.stocksip.features.paymentsandsubscriptions.accounts.presentation.account.AccountViewModel
import com.liquotrack.stocksip.shared.ui.components.NavDrawer
import com.liquotrack.stocksip.shared.ui.components.TopBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierSearchScreen(
    onNavigate: (String) -> Unit = {},
    onMenuClick: () -> Unit,
    onSupplierSelected: (String) -> Unit, // accountId
    onLogout: () -> Unit = {},
    loginViewModel: LoginViewModel = hiltViewModel(),
    accountViewModel: AccountViewModel = hiltViewModel(),
    viewModel: SupplierSearchViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    val bg = Color(0xFFF4ECEC)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val isLoggedOut by loginViewModel.isLoggedOut.collectAsState()
    val userRole by accountViewModel.accountRole.collectAsState()

    // ViewModel states
    val suppliers by viewModel.suppliers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val filteredSuppliers = remember(query, suppliers) {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) {
            suppliers
        } else {
            suppliers.filter { supplier ->
                supplier.account.business.businessName.contains(normalizedQuery, ignoreCase = true) ||
                        supplier.account.business.businessEmail.contains(normalizedQuery, ignoreCase = true) ||
                        supplier.catalogs.any { catalog ->
                            catalog.name.contains(normalizedQuery, ignoreCase = true) ||
                                    catalog.description.contains(normalizedQuery, ignoreCase = true)
                        }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadSuppliers()
    }

    LaunchedEffect(isLoggedOut) {
        if (isLoggedOut) {
            onLogout()
            loginViewModel.resetLogoutState()
        }
    }

    LaunchedEffect(userRole) {
        if (userRole == null) accountViewModel.loadAccountRoleFromStorage()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavDrawer(
                currentRoute = "supplier_search",
                onNavigate = onNavigate,
                onClose = { scope.launch { drawerState.close() } },
                onLogout = { loginViewModel.logout() },
                userRole = userRole
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopBar(
                    title = stringResource(id = R.string.suppliers_title),
                    showBackButton = false,
                    onNavigationClick = { scope.launch { drawerState.open() } }
                )
            },
            containerColor = bg
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Search bar
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(id = R.string.search_supplier_hint), color = Color.Gray) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = stringResource(id = R.string.search_icon_desc),
                            tint = Color.Gray
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                when {
                    isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF8B4C5C))
                        }
                    }

                    error != null -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(id = R.string.error_loading_suppliers), color = Color.Red)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(error ?: "", color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { viewModel.loadSuppliers() }) {
                                    Text(stringResource(id = R.string.retry_button))
                                }
                            }
                        }
                    }

                    else -> {
                        if (filteredSuppliers.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(id = R.string.no_suppliers_found), color = Color.Gray)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                item {
                                    Text(
                                        text = stringResource(id = R.string.all_supplier_catalogs_title),
                                        color = Color(0xFF8B4C5C),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(id = R.string.all_supplier_catalogs_subtitle),
                                        color = Color.Gray,
                                        fontSize = 14.sp
                                    )
                                }

                                items(
                                    items = filteredSuppliers,
                                    key = { supplier -> supplier.account.id }
                                ) { supplier ->
                                    SupplierPreviewCard(
                                        supplierName = supplier.account.business.businessName,
                                        supplierEmail = supplier.account.business.businessEmail,
                                        catalogCount = supplier.catalogs.size,
                                        productCount = supplier.catalogs.sumOf { it.catalogItems.size },
                                        catalogPreviews = supplier.catalogs.take(3).map { catalog ->
                                            CatalogPreview(
                                                name = catalog.name,
                                                description = catalog.description,
                                                productCount = catalog.catalogItems.size
                                            )
                                        },
                                        hiddenCatalogCount = (supplier.catalogs.size - 3).coerceAtLeast(0),
                                        onClick = { onSupplierSelected(supplier.account.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class CatalogPreview(
    val name: String,
    val description: String,
    val productCount: Int
)

@Composable
private fun SupplierPreviewCard(
    supplierName: String,
    supplierEmail: String,
    catalogCount: Int,
    productCount: Int,
    catalogPreviews: List<CatalogPreview>,
    hiddenCatalogCount: Int,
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
                        supplierName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        supplierEmail,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(id = R.string.catalogs_available_label, catalogCount),
                        color = Color(0xFF8B4C5C),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        stringResource(id = R.string.products_count_label, productCount),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (catalogPreviews.isEmpty()) {
                Text(
                    stringResource(id = R.string.no_catalogs_available),
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    catalogPreviews.forEach { catalog ->
                        CatalogPreviewRow(catalog)
                    }

                    if (hiddenCatalogCount > 0) {
                        Text(
                            stringResource(id = R.string.more_catalogs_label, hiddenCatalogCount),
                            color = Color(0xFF8B4C5C),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                stringResource(id = R.string.view_supplier_catalogs_hint),
                color = Color(0xFF8B4C5C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CatalogPreviewRow(catalog: CatalogPreview) {
    Surface(
        color = Color(0xFFF8EFEF),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    catalog.name,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (catalog.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        catalog.description,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                stringResource(id = R.string.products_count_label, catalog.productCount),
                color = Color(0xFF8B4C5C),
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        }
    }
}
