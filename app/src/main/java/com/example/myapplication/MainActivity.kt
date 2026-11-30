package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

// Estrutura de dados de cada despesa
data class Gasto(
    val id: Int,
    val descricao: String,
    val valor: Double,
    val categoria: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                MeuAppDeGastos()
            }
        }
    }
}

// Funções auxiliares para gravar e recuperar os dados no telemóvel (Armazenamento Persistente)
fun salvarDadosNoDispositivo(context: Context, lista: List<Gasto>, meta: Double) {
    val prefs: SharedPreferences = context.getSharedPreferences("preferencias_gastos", Context.MODE_PRIVATE)
    val editor = prefs.edit()

    editor.putFloat("meta_mensal", meta.toFloat())

    // Converte a lista para formato JSON para conseguir guardar no SharedPreferences
    val jsonArray = JSONArray()
    for (gasto in lista) {
        val obj = JSONObject().apply {
            put("id", gasto.id)
            put("descricao", gasto.descricao)
            put("valor", gasto.valor)
            put("categoria", gasto.categoria)
        }
        jsonArray.put(obj)
    }
    editor.putString("lista_gastos", jsonArray.toString())
    editor.apply()
}

fun carregarGastosDoDispositivo(context: Context): List<Gasto> {
    val prefs: SharedPreferences = context.getSharedPreferences("preferencias_gastos", Context.MODE_PRIVATE)
    val jsonString = prefs.getString("lista_gastos", null) ?: return emptyList()

    val lista = mutableListOf<Gasto>()
    try {
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            lista.add(
                Gasto(
                    id = obj.getInt("id"),
                    descricao = obj.getString("descricao"),
                    valor = obj.getDouble("valor"),
                    categoria = obj.getString("categoria")
                )
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return lista
}

fun carregarMetaDoDispositivo(context: Context): Double {
    val prefs: SharedPreferences = context.getSharedPreferences("preferencias_gastos", Context.MODE_PRIVATE)
    return prefs.getFloat("meta_mensal", 500.0f).toDouble()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeuAppDeGastos() {
    val context = LocalContext.current

    var telaAtual by remember { mutableStateOf("inicio") }

    // Recupera os dados guardados no dispositivo ao abrir o app
    val listaGastos = remember {
        val salvos = carregarGastosDoDispositivo(context)
        if (salvos.isNotEmpty()) {
            mutableStateListOf(*salvos.toTypedArray())
        } else {
            mutableStateListOf(
                Gasto(1, "Café na padaria", 8.50, "Alimentação"),
                Gasto(2, "Passagem ônibus", 12.00, "Transporte"),
                Gasto(3, "Internet fibra", 99.90, "Contas")
            )
        }
    }

    var metaMensal by remember { mutableDoubleStateOf(carregarMetaDoDispositivo(context)) }
    var campoNovaMeta by remember { mutableStateOf(metaMensal.toString()) }

    var campoDescricao by remember { mutableStateOf("") }
    var campoValor by remember { mutableStateOf("") }
    var campoCategoria by remember { mutableStateOf("Alimentação") }
    var avisoErro by remember { mutableStateOf("") }

    val verdeEscuro = Color(0xFF1B5E20)
    val verdeMedio = Color(0xFF2E7D32)
    val verdeClaroFundo = Color(0xFFE8F5E9)

    when (telaAtual) {
        // TELA 1: INÍCIO
        "inicio" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(verdeEscuro, Color(0xFF4CAF50))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Ícone",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Controle Financeiro",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Organize suas despesas diárias sem complicação",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    Button(
                        onClick = { telaAtual = "lista" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(54.dp)
                    ) {
                        Text(
                            text = "Acessar Aplicativo",
                            color = verdeEscuro,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // TELA 2: LISTAGEM
        "lista" -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Meus Gastos", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { telaAtual = "inicio" }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                            }
                        },
                        actions = {
                            IconButton(onClick = { telaAtual = "resumo" }) {
                                Icon(Icons.Default.Info, contentDescription = "Metas")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = verdeMedio,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            campoDescricao = ""
                            campoValor = ""
                            avisoErro = ""
                            telaAtual = "cadastro"
                        },
                        containerColor = verdeEscuro,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Adicionar")
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF5F5F5))
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = verdeClaroFundo),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total acumulado", fontSize = 14.sp, color = verdeMedio)
                                Spacer(modifier = Modifier.height(4.dp))
                                val somaTotal = listaGastos.sumOf { it.valor }
                                Text(
                                    text = "R$ %.2f".format(somaTotal),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = verdeEscuro
                                )
                            }

                            OutlinedButton(
                                onClick = { telaAtual = "resumo" },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Ver Meta", color = verdeEscuro)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Lançamentos recentes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (listaGastos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Nenhum gasto registrado ainda.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(listaGastos, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.descricao, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                            Text(item.categoria, fontSize = 12.sp, color = Color.Gray)
                                        }

                                        Text(
                                            text = "R$ %.2f".format(item.valor),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = verdeMedio
                                        )

                                        IconButton(onClick = {
                                            listaGastos.remove(item)
                                            salvarDadosNoDispositivo(context, listaGastos, metaMensal)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Apagar",
                                                tint = Color.Gray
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

        // TELA 3: CADASTRO
        "cadastro" -> {
            val opcoesCategoria = listOf("Alimentação", "Transporte", "Contas", "Lazer")

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Adicionar Despesa", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { telaAtual = "lista" }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = verdeMedio,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White
                        )
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Preencha os dados do gasto",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = verdeEscuro
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = campoDescricao,
                        onValueChange = { campoDescricao = it },
                        label = { Text("O que você comprou?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = campoValor,
                        onValueChange = { campoValor = it },
                        label = { Text("Valor (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Categoria:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        opcoesCategoria.forEach { cat ->
                            FilterChip(
                                selected = campoCategoria == cat,
                                onClick = { campoCategoria = cat },
                                label = { Text(cat, fontSize = 12.sp) }
                            )
                        }
                    }

                    if (avisoErro.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = avisoErro, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            if (campoDescricao.isBlank() || campoValor.isBlank()) {
                                avisoErro = "Preencha a descrição e o valor."
                            } else {
                                val valorNumerico = campoValor.replace(",", ".").toDoubleOrNull()
                                if (valorNumerico == null || valorNumerico <= 0) {
                                    avisoErro = "Digite um valor válido maior que zero."
                                } else {
                                    val proximoId = (listaGastos.maxOfOrNull { it.id } ?: 0) + 1
                                    listaGastos.add(
                                        Gasto(
                                            id = proximoId,
                                            descricao = campoDescricao.trim(),
                                            valor = valorNumerico,
                                            categoria = campoCategoria
                                        )
                                    )
                                    // Salva no armazenamento persistente do telemóvel
                                    salvarDadosNoDispositivo(context, listaGastos, metaMensal)
                                    telaAtual = "lista"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = verdeEscuro),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Salvar Lançamento", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // TELA 4: RESUMO E METAS
        "resumo" -> {
            val totalGasto = listaGastos.sumOf { it.valor }
            val restante = metaMensal - totalGasto
            val porcentagemUso = if (metaMensal > 0) (totalGasto / metaMensal).toFloat().coerceIn(0f, 1f) else 0f

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Resumo e Meta Mensal", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { telaAtual = "lista" }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = verdeMedio,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White
                        )
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = verdeClaroFundo)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Progresso do Orçamento", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = verdeEscuro)
                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { porcentagemUso },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp),
                                color = if (totalGasto > metaMensal) Color.Red else verdeEscuro,
                                trackColor = Color.White
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Gasto atual: R$ %.2f de R$ %.2f".format(totalGasto, metaMensal))
                            Text(
                                text = if (restante >= 0) "Você ainda pode gastar: R$ %.2f".format(restante)
                                else "Atenção! Passou do limite em: R$ %.2f".format(-restante),
                                fontWeight = FontWeight.Bold,
                                color = if (restante >= 0) verdeMedio else Color.Red
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Alterar limite mensal (R$)", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = campoNovaMeta,
                            onValueChange = { campoNovaMeta = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                val nova = campoNovaMeta.replace(",", ".").toDoubleOrNull()
                                if (nova != null && nova > 0) {
                                    metaMensal = nova
                                    salvarDadosNoDispositivo(context, listaGastos, metaMensal)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = verdeEscuro),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Atualizar")
                        }
                    }
                }
            }
        }
    }
}