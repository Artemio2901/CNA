package com.example.cna

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cna.theme.CNATheme
import com.example.cna.ui.Screen.NoteEvent
import com.example.cna.ui.Screen.NoteScreen
import com.example.cna.ui.Screen.TareaEvent
import com.example.cna.ui.Screen.TaskViewModel
import com.example.cna.ui.Screen.taskScreen
import dagger.hilt.android.AndroidEntryPoint
import com.example.cna.ui.Screen.NoteViewModel as NoteViewModel

// Enum para definir los tipos de pantalla
enum class WindowSizeClass { COMPACT, MEDIUM, EXPANDED }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CNATheme {
                val navController = rememberNavController()
                val showFloatingButtons = remember { mutableStateOf(true) }

                navController.addOnDestinationChangedListener { _, destination, _ ->
                    showFloatingButtons.value = when (destination.route) {
                        "mainScreen" -> true
                        else -> false
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Proyecto Movil") },
                            colors = TopAppBarDefaults.mediumTopAppBarColors(
                                containerColor = Color(0xFF3F51B5),
                                titleContentColor = Color.White
                            )
                        )
                    },
                    floatingActionButton = {
                        if (showFloatingButtons.value) {
                            // Determinar el tamaño de pantalla
                            val windowSize = rememberWindowSizeClass()

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        end = if (windowSize == WindowSizeClass.COMPACT) 16.dp else 32.dp,
                                        bottom = if (windowSize == WindowSizeClass.COMPACT) 16.dp else 32.dp
                                    ),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                FloatingActionButton(
                                    onClick = {
                                        try {
                                            navController.navigate("AddEditNote/-1")
                                        } catch (e: Exception) {
                                            Log.e("MainActivity", "Navigation error: ${e.message}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NoteAdd,
                                        contentDescription = "Agregar nota"
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                FloatingActionButton(
                                    onClick = {
                                        try {
                                            navController.navigate("AddEditTask/-1")
                                        } catch (e: Exception) {
                                            Log.e("MainActivity", "Navigation error: ${e.message}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TaskAlt,
                                        contentDescription = "Agregar tarea"
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavigationHost(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToEditNote = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
    }
}

// Función para determinar el tamaño de pantalla
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    return when {
        screenWidth < 600.dp -> WindowSizeClass.COMPACT
        screenWidth < 840.dp -> WindowSizeClass.MEDIUM
        else -> WindowSizeClass.EXPANDED
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onNavigateToEditNote: () -> Unit,
    onNavigateBack: () -> Unit
) {
    NavHost(navController = navController, startDestination = "mainScreen") {
        composable("mainScreen") {
            MainScreen(
                modifier = modifier,
                onEditNote = { noteId ->
                    navController.navigate("AddEditNote/$noteId")
                },
                onEditTask = { tareaId ->
                    navController.navigate("AddEditTask/$tareaId")
                }
            )
        }
        composable("AddEditNote/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toIntOrNull()
            val viewModel: NoteViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            NoteScreen(
                state = state,
                noteId = noteId,
                onEvent = { event ->
                    when (event) {
                        is NoteEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        composable("AddEditTask/{taskId}") { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")?.toIntOrNull()
            val taskViewModel: TaskViewModel = hiltViewModel()
            val state by taskViewModel.state.collectAsState()

            taskScreen(
                state = state,
                tareaid = taskId,
                onEvent = { event ->
                    when (event) {
                        is TareaEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        else -> taskViewModel.onEvent(event)
                    }
                }
            )
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit
) {
    val context = LocalContext.current
    val noteViewModel: NoteViewModel = hiltViewModel()
    val taskViewModel: TaskViewModel = hiltViewModel()

    val notes by noteViewModel.notes.collectAsState(initial = emptyList())
    val tasks by taskViewModel.tasks.collectAsState(initial = emptyList())

    // Favorite filter removed
    val displayedNotes = notes

    val windowSize = rememberWindowSizeClass()

    // Diseño adaptable basado en el tamaño de pantalla
    when (windowSize) {
        WindowSizeClass.COMPACT -> {
            // Diseño vertical para pantallas pequeñas
            CompactLayout(
                notes = displayedNotes.map { (it.id ?: -1) to Triple(it.title, it.content, it.isFavorite) },
                tasks = tasks.map { (it.id ?: -1) to (it.title to it.content) },
                onEditNote = onEditNote,
                onEditTask = onEditTask,
                modifier = modifier
            )
        }
        WindowSizeClass.MEDIUM -> {
            // Diseño de dos columnas para tablets medianas
            MediumLayout(
                notes = displayedNotes.map { (it.id ?: -1) to Triple(it.title, it.content, it.isFavorite) },
                tasks = tasks.map { (it.id ?: -1) to (it.title to it.content) },
                onEditNote = onEditNote,
                onEditTask = onEditTask,
                modifier = modifier
            )
        }
        WindowSizeClass.EXPANDED -> {
            // Diseño expandido para tablets grandes
            ExpandedLayout(
                notes = displayedNotes.map { (it.id ?: -1) to Triple(it.title, it.content, it.isFavorite) },
                tasks = tasks.map { (it.id ?: -1) to (it.title to it.content) },
                onEditNote = onEditNote,
                onEditTask = onEditTask,
                modifier = modifier
            )
        }
    }
}

// Layout compacto (teléfonos)
@Composable
fun CompactLayout(
    notes: List<Pair<Int, Triple<String, String, Boolean>>>,
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider(thickness = 2.dp, color = Color(0xFF3F51B5))
        Spacer(modifier = Modifier.height(8.dp))

        // Notas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.notes),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
        AdaptiveNoteList(
            notes = notes,
            onEditNote = onEditNote,
            windowSize = WindowSizeClass.COMPACT
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tareas
        Text(
            text = stringResource(id = R.string.tasks),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(8.dp)
        )
        AdaptiveTaskList(
            tasks = tasks,
            onEditTask = onEditTask,
            windowSize = WindowSizeClass.COMPACT
        )
    }
}

// Layout para tablets medianas
@Composable
fun MediumLayout(
    notes: List<Pair<Int, Triple<String, String, Boolean>>>,
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Columna para Notas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.notes),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
                // Favorite filter icon removed
            }
            AdaptiveNoteList(
                notes = notes,
                onEditNote = onEditNote,
                windowSize = WindowSizeClass.MEDIUM
            )
        }

        // Divider vertical
        HorizontalDivider(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight(),
            color = Color(0xFF3F51B5),
            thickness = 2.dp
        )

        // Columna para Tareas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.tasks),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
            AdaptiveTaskList(
                tasks = tasks,
                onEditTask = onEditTask,
                windowSize = WindowSizeClass.MEDIUM
            )
        }
    }
}

// Layout para tablets grandes
@Composable
fun ExpandedLayout(
    notes: List<Pair<Int, Triple<String, String, Boolean>>>,
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        // Notas - más espacio en tablets grandes
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight()
                .padding(end = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.notes),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
                // Favorite filter icon removed
            }
            AdaptiveNoteList(
                notes = notes,
                onEditNote = onEditNote,
                windowSize = WindowSizeClass.EXPANDED
            )
        }

        // Divider vertical
        HorizontalDivider(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight(),
            color = Color(0xFF3F51B5),
            thickness = 3.dp
        )

        // Tareas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.tasks),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
            AdaptiveTaskList(
                tasks = tasks,
                onEditTask = onEditTask,
                windowSize = WindowSizeClass.EXPANDED
            )
        }
    }
}

// Lista adaptable de notas
@Composable
fun AdaptiveNoteList(
    notes: List<Pair<Int, Triple<String, String, Boolean>>>,
    onEditNote: (Int) -> Unit,
    windowSize: WindowSizeClass
) {
    val columns = when (windowSize) {
        WindowSizeClass.COMPACT -> GridCells.Fixed(2)
        WindowSizeClass.MEDIUM -> GridCells.Adaptive(minSize = 180.dp)
        WindowSizeClass.EXPANDED -> GridCells.Adaptive(minSize = 200.dp)
    }

    val cardHeight = when (windowSize) {
        WindowSizeClass.COMPACT -> 100.dp
        WindowSizeClass.MEDIUM -> 120.dp
        WindowSizeClass.EXPANDED -> 140.dp
    }

    LazyVerticalGrid(
        columns = columns,
        contentPadding = PaddingValues(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(notes.size) { index ->
            val (id, note) = notes[index]
            AdaptiveNoteCard(
                title = note.first,
                content = note.second,
                onClick = { onEditNote(id) },
                cardHeight = cardHeight,
                windowSize = windowSize
            )
        }
    }
}

// Lista adaptable de tareas
@Composable
fun AdaptiveTaskList(
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditTask: (Int) -> Unit,
    windowSize: WindowSizeClass
) {
    val columns = when (windowSize) {
        WindowSizeClass.COMPACT -> GridCells.Fixed(2)
        WindowSizeClass.MEDIUM -> GridCells.Adaptive(minSize = 180.dp)
        WindowSizeClass.EXPANDED -> GridCells.Adaptive(minSize = 200.dp)
    }

    val cardHeight = when (windowSize) {
        WindowSizeClass.COMPACT -> 100.dp
        WindowSizeClass.MEDIUM -> 120.dp
        WindowSizeClass.EXPANDED -> 140.dp
    }

    LazyVerticalGrid(
        columns = columns,
        contentPadding = PaddingValues(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tasks.size) { index ->
            val (id, task) = tasks[index]
            AdaptiveTaskCard(
                title = task.first,
                content = task.second,
                onClick = { onEditTask(id) },
                cardHeight = cardHeight,
                windowSize = windowSize
            )
        }
    }
}

// Tarjeta adaptable para notas
@Composable
fun AdaptiveNoteCard(
    title: String,
    content: String,
    onClick: () -> Unit,
    cardHeight: Dp,
    windowSize: WindowSizeClass
) {
    val fontSizeTitle = when (windowSize) {
        WindowSizeClass.COMPACT -> 18.sp
        WindowSizeClass.MEDIUM -> 20.sp
        WindowSizeClass.EXPANDED -> 22.sp
    }

    val fontSizeContent = when (windowSize) {
        WindowSizeClass.COMPACT -> 14.sp
        WindowSizeClass.MEDIUM -> 16.sp
        WindowSizeClass.EXPANDED -> 18.sp
    }

    val padding = when (windowSize) {
        WindowSizeClass.COMPACT -> 8.dp
        WindowSizeClass.MEDIUM -> 12.dp
        WindowSizeClass.EXPANDED -> 16.dp
    }

    // State for expanded/collapsed view on tablets
    var isExpanded by remember { mutableStateOf(true) }
    
    // On tablets (Medium/Expanded), default to collapsed or allow toggling?
    // User said "se puedan ocultar las notas y se buelvan a desplegar" (hide and reveal).
    // Let's assume they start visible but can be hidden.
    // Or maybe they want them to be collapsible.
    
    val isTablet = windowSize != WindowSizeClass.COMPACT
    
    Card(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .then(if (isTablet && !isExpanded) Modifier.height(60.dp) else Modifier.height(cardHeight)) // Adjust height if collapsed
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0E6F8)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizeTitle,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )
                
                if (isTablet) {
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Color.Black
                        )
                    }
                }
            }
            
            if (!isTablet || isExpanded) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = content,
                    fontSize = fontSizeContent,
                    maxLines = when (windowSize) {
                        WindowSizeClass.COMPACT -> 3
                        WindowSizeClass.MEDIUM -> 4
                        WindowSizeClass.EXPANDED -> 5
                    },
                    color = Color.Black
                )
            }
        }
    }
}

// Tarjeta adaptable para tareas
@Composable
fun AdaptiveTaskCard(
    title: String,
    content: String,
    onClick: () -> Unit,
    cardHeight: Dp,
    windowSize: WindowSizeClass
) {
    val fontSizeTitle = when (windowSize) {
        WindowSizeClass.COMPACT -> 18.sp
        WindowSizeClass.MEDIUM -> 20.sp
        WindowSizeClass.EXPANDED -> 22.sp
    }

    val fontSizeContent = when (windowSize) {
        WindowSizeClass.COMPACT -> 14.sp
        WindowSizeClass.MEDIUM -> 16.sp
        WindowSizeClass.EXPANDED -> 18.sp
    }

    val padding = when (windowSize) {
        WindowSizeClass.COMPACT -> 8.dp
        WindowSizeClass.MEDIUM -> 12.dp
        WindowSizeClass.EXPANDED -> 16.dp
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(cardHeight)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFDFFFD6)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeTitle,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = content,
                fontSize = fontSizeContent,
                maxLines = when (windowSize) {
                    WindowSizeClass.COMPACT -> 3
                    WindowSizeClass.MEDIUM -> 4
                    WindowSizeClass.EXPANDED -> 5
                },
                color = Color.Black
            )
        }
    }
}

// Mantener las funciones originales para compatibilidad
@Composable
fun NoteList(notes: List<Pair<Int, Triple<String, String, Boolean>>>, onEditNote: (Int) -> Unit) {
    AdaptiveNoteList(notes = notes, onEditNote = onEditNote, windowSize = WindowSizeClass.COMPACT)
}

@Composable
fun TaskList(tasks: List<Pair<Int, Pair<String, String>>>, onEditTask: (Int) -> Unit) {
    AdaptiveTaskList(tasks = tasks, onEditTask = onEditTask, windowSize = WindowSizeClass.COMPACT)
}

@Composable
fun NoteCard(title: String, content: String, onClick: () -> Unit) {
    AdaptiveNoteCard(
        title = title,
        content = content,
        onClick = onClick,
        cardHeight = 100.dp,
        windowSize = WindowSizeClass.COMPACT
    )
}

@Composable
fun TaskCard(title: String, content: String, onClick: () -> Unit) {
    AdaptiveTaskCard(
        title = title,
        content = content,
        onClick = onClick,
        cardHeight = 100.dp,
        windowSize = WindowSizeClass.COMPACT
    )
}