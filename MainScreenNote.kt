package com.example.cna

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

                // Manejar navegación desde notificación
                LaunchedEffect(Unit) {
                    intent?.getIntExtra("taskId", -1)?.let { taskId ->
                        if (taskId != -1) {
                            navController.navigate("AddEditTask/$taskId")
                        }
                    }
                }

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

    val windowSize = rememberWindowSizeClass()

    // Diseño adaptable basado en el tamaño de pantalla
    when (windowSize) {
        WindowSizeClass.COMPACT -> {
            // Diseño vertical para pantallas pequeñas
            CompactLayout(
                notes = notes.map { (it.id ?: -1) to (it.title to it.content) },
                tasks = tasks.map { (it.id ?: -1) to (it.title to it.content) },
                onEditNote = onEditNote,
                onEditTask = onEditTask,
                modifier = modifier
            )
        }
        WindowSizeClass.MEDIUM -> {
            // Diseño de dos columnas para tablets medianas
            MediumLayout(
                notes = notes.map { (it.id ?: -1) to (it.title to it.content) },
                tasks = tasks.map { (it.id ?: -1) to (it.title to it.content) },
                onEditNote = onEditNote,
                onEditTask = onEditTask,
                modifier = modifier
            )
        }
        WindowSizeClass.EXPANDED -> {
            // Diseño expandido para tablets grandes
            ExpandedLayout(
                notes = notes.map { (it.id ?: -1) to (it.title to it.content) },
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
    notes: List<Pair<Int, Pair<String, String>>>,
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
        Text(
            text = stringResource(id = R.string.notes),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(8.dp)
        )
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

// Layout para tablets medianas - Master-Detail
@Composable
fun MediumLayout(
    notes: List<Pair<Int, Pair<String, String>>>,
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado para rastrear el elemento seleccionado
    var selectedType by remember { mutableStateOf<String?>(null) } // "note" o "task"
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var selectedTitle by remember { mutableStateOf("") }
    var selectedContent by remember { mutableStateOf("") }
    
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Panel izquierdo (30%) - Lista de notas y tareas
        Column(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight()
                .padding(end = 8.dp)
        ) {
            // Sección de Notas
            Text(
                text = stringResource(id = R.string.notes),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(4.dp)
            ) {
                items(notes.size) { index ->
                    val (id, note) = notes[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                selectedType = "note"
                                selectedId = id
                                selectedTitle = note.first
                                selectedContent = note.second
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedType == "note" && selectedId == id) 
                                Color(0xFFBBDEFB) else Color(0xFFE0E6F8)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = note.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                color = Color.Black
                            )
                            Text(
                                text = note.second,
                                fontSize = 12.sp,
                                maxLines = 2,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Sección de Tareas
            Text(
                text = stringResource(id = R.string.tasks),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(4.dp)
            ) {
                items(tasks.size) { index ->
                    val (id, task) = tasks[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                selectedType = "task"
                                selectedId = id
                                selectedTitle = task.first
                                selectedContent = task.second
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedType == "task" && selectedId == id) 
                                Color(0xFFC8E6C9) else Color(0xFFDFFFD6)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = task.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                color = Color.Black
                            )
                            Text(
                                text = task.second,
                                fontSize = 12.sp,
                                maxLines = 2,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
        
        // Divider vertical
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .background(Color(0xFF3F51B5))
        )
        
        // Panel derecho (70%) - Detalle del elemento seleccionado
        Box(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight()
                .padding(start = 8.dp)
        ) {
            if (selectedId != null && selectedType != null) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        // Título
                        Text(
                            text = selectedTitle,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        // Contenido
                        Text(
                            text = selectedContent,
                            fontSize = 16.sp,
                            color = Color.DarkGray,
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 16.dp)
                        )
                        
                        // Botón para editar
                        Button(
                            onClick = {
                                if (selectedType == "note") {
                                    onEditNote(selectedId!!)
                                } else {
                                    onEditTask(selectedId!!)
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Editar")
                        }
                    }
                }
            } else {
                // Mensaje cuando no hay selección
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Selecciona una nota o tarea para ver los detalles",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}


// Layout para tablets grandes - Master-Detail
@Composable
fun ExpandedLayout(
    notes: List<Pair<Int, Pair<String, String>>>,
    tasks: List<Pair<Int, Pair<String, String>>>,
    onEditNote: (Int) -> Unit,
    onEditTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado para rastrear el elemento seleccionado
    var selectedType by remember { mutableStateOf<String?>(null) } // "note" o "task"
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var selectedTitle by remember { mutableStateOf("") }
    var selectedContent by remember { mutableStateOf("") }
    
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Panel izquierdo (30%) - Lista de notas y tareas
        Column(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight()
                .padding(end = 12.dp)
        ) {
            // Sección de Notas
            Text(
                text = stringResource(id = R.string.notes),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(6.dp)
            ) {
                items(notes.size) { index ->
                    val (id, note) = notes[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                selectedType = "note"
                                selectedId = id
                                selectedTitle = note.first
                                selectedContent = note.second
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedType == "note" && selectedId == id) 
                                Color(0xFFBBDEFB) else Color(0xFFE0E6F8)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = note.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                color = Color.Black
                            )
                            Text(
                                text = note.second,
                                fontSize = 14.sp,
                                maxLines = 2,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Sección de Tareas
            Text(
                text = stringResource(id = R.string.tasks),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(6.dp)
            ) {
                items(tasks.size) { index ->
                    val (id, task) = tasks[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                selectedType = "task"
                                selectedId = id
                                selectedTitle = task.first
                                selectedContent = task.second
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedType == "task" && selectedId == id) 
                                Color(0xFFC8E6C9) else Color(0xFFDFFFD6)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = task.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                color = Color.Black
                            )
                            Text(
                                text = task.second,
                                fontSize = 14.sp,
                                maxLines = 2,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
        
        // Divider vertical
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .background(Color(0xFF3F51B5))
        )
        
        // Panel derecho (70%) - Detalle del elemento seleccionado
        Box(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight()
                .padding(start = 12.dp)
        ) {
            if (selectedId != null && selectedType != null) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        // Título
                        Text(
                            text = selectedTitle,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                        
                        // Contenido
                        Text(
                            text = selectedContent,
                            fontSize = 18.sp,
                            color = Color.DarkGray,
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 20.dp)
                        )
                        
                        // Botón para editar
                        Button(
                            onClick = {
                                if (selectedType == "note") {
                                    onEditNote(selectedId!!)
                                } else {
                                    onEditTask(selectedId!!)
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Editar", fontSize = 16.sp)
                        }
                    }
                }
            } else {
                // Mensaje cuando no hay selección
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Selecciona una nota o tarea para ver los detalles",
                        fontSize = 20.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// Lista adaptable de notas
@Composable
fun AdaptiveNoteList(
    notes: List<Pair<Int, Pair<String, String>>>,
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

    Card(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(cardHeight)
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
fun NoteList(notes: List<Pair<Int, Pair<String, String>>>, onEditNote: (Int) -> Unit) {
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