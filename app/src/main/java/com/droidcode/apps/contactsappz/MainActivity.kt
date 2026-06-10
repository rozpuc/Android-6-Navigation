package com.droidcode.apps.contactsappz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.droidcode.apps.contactsappz.ui.theme.ContactsAppZTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContactsAppZTheme {
                ContactsNavigation()
            }
        }
    }
}

private object Routes {
    const val CONTACTS_LIST = "contacts"
    const val CONTACT_DETAILS = "contactDetails/{contactIndex}"

    fun contactDetails(contactIndex: Int): String {
        return "contactDetails/$contactIndex"
    }
}

@Composable
fun ContactsNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.CONTACTS_LIST
    ) {
        composable(route = Routes.CONTACTS_LIST) {
            ContactsScreen(
                onContactClick = { contactIndex ->
                    navController.navigate(Routes.contactDetails(contactIndex))
                }
            )
        }

        composable(
            route = Routes.CONTACT_DETAILS,
            arguments = listOf(
                navArgument("contactIndex") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val contactIndex = backStackEntry.arguments?.getInt("contactIndex") ?: 0
            val contact = sampleContacts.getOrNull(contactIndex)

            if (contact != null) {
                ContactDetailsScreen(
                    state = contact.toContactDetailsUiState(),
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFavoriteClick = {},
                    onCallClick = {},
                    onEmailClick = {},
                    onEditClick = {}
                )
            } else {
                Text(text = "Nie znaleziono kontaktu")
            }
        }
    }
}

val sampleFirstNames = listOf("John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah")
val sampleLastNames = listOf("Doe", "Smith", "Brown", "Johnson", "Williams", "Jones", "Garcia", "Miller", "Davis", "Wilson")

val sampleContacts = (1..100000).map { index ->
    ContactData(
        firstName = sampleFirstNames[index % sampleFirstNames.size],
        lastName = sampleLastNames[index % sampleLastNames.size],
        isFavorite = index % 5 == 0,
        imageUrl = "https://picsum.photos/seed/$index/100/100"
    )
}

@Composable
fun ContactsScreen(
    onContactClick: (Int) -> Unit = {}
) {
    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues)
        ) {
            stickyHeader {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    HeaderItem()
                }
            }

            itemsIndexed(sampleContacts) { index, contact ->
                ContactItem(
                    data = contact,
                    onClick = {
                        onContactClick(index)
                    }
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ContactsAppZTheme {
        Greeting("Android")
    }
}

@Composable
fun HeaderItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    )
    {
        Text(
//        modifier = Modifier
//            .clickable {
//                //
//            }
//            .padding(
//                horizontal = 16.dp,
//                vertical = 8.dp
//            ),
            text = stringResource(R.string.contacts),
            color = Color.Black,
            style = MaterialTheme.typography.titleLarge
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun HeaderItemPreview() {
    ContactsAppZTheme {
        HeaderItem()
    }
}


@Composable
fun ContactItem(
    data: ContactData,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("contact-item-${data.firstName}-${data.lastName}")
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = data.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.size(4.dp))
            Row {
                Text(
                    text = data.firstName
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = data.lastName
                )
            }
        }
        if (data.isFavorite) { // AnimatedVisibility
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null
            )
        }
    }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactItemPreview() {
    ContactsAppZTheme {
        ContactItem(
            data = ContactData(
                firstName = "John",
                lastName = "Doe",
                isFavorite = true,
                imageUrl = null
            ),
            onClick = {}
        )
    }
}

data class ContactData(
    val firstName: String,
    val lastName: String,
    val isFavorite: Boolean,
    val imageUrl: String? = null
)

private fun ContactData.toContactDetailsUiState() = ContactDetailsUiState(
    name = "$firstName $lastName",
    relation = "Kontakt",
    email = "${firstName.lowercase()}.${lastName.lowercase()}@gmail.com",
    phone = "+48 500 600 700",
    city = "Krakow",
    birthday = "9 czerwca",
    imageUrl = imageUrl
)
