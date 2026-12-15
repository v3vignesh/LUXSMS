package com.luxsms.app

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luxsms.app.data.*
import java.text.DateFormat
import java.util.Date

private val Obsidian=Color(0xFF080B10)
private val Panel=Color(0xFF151C25)
private val Silver=Color(0xFFDCE8F2)
private val Muted=Color(0xFF8998A8)
private val Ice=Color(0xFF9FCBE8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { LuxSmsApp() } }
}

@Composable
private fun LuxSmsApp() {
    val context= LocalContext.current
    val smsRepo= remember { SmsRepository(context) }; val contactsRepo= remember { ContactsRepository(context) }
    var tab by remember { mutableStateOf(0) }; var selected by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }; var threads by remember { mutableStateOf(emptyList<SmsThread>()) }
    var contacts by remember { mutableStateOf(emptyList<DeviceContact>()) }; var dark by remember { mutableStateOf(true) }
    var soundUri by remember { mutableStateOf<Uri?>(null) }; var status by remember { mutableStateOf("Ready") }
    val permissions= rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        status=if(grants.values.any { it }) "Permissions updated" else "Permissions not granted"; refreshData(context,smsRepo,contactsRepo,{threads=it},{contacts=it})
    }
    val roleLauncher=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { status=if(Build.VERSION.SDK_INT>=29 && context.getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_SMS)) "LuxSMS is the default SMS app" else "Default SMS role not changed"; refreshData(context,smsRepo,contactsRepo,{threads=it},{contacts=it}) }
    val soundPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null){ soundUri=uri; try { context.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_:Exception){} } }
    fun requestAccess() {
        val needed= mutableListOf(Manifest.permission.READ_SMS,Manifest.permission.RECEIVE_SMS,Manifest.permission.SEND_SMS,Manifest.permission.READ_CONTACTS)
        if(Build.VERSION.SDK_INT>=33) needed+=Manifest.permission.POST_NOTIFICATIONS
        permissions.launch(needed.toTypedArray())
    }
    LaunchedEffect(Unit) { refreshData(context,smsRepo,contactsRepo,{threads=it},{contacts=it}) }
    MaterialTheme(colorScheme=darkColorScheme(background=Obsidian,surface=Panel,primary=Ice,onPrimary=Obsidian,onBackground=Silver,onSurface=Silver)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111A25),Obsidian,Color(0xFF06080C))))) {
            if(selected!=null) ChatScreen(selected!!,smsRepo,onBack={ selected=null; refreshData(context,smsRepo,contactsRepo,{threads=it},{contacts=it}) })
            else Column(Modifier.fillMaxSize().padding(horizontal=20.dp)) {
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) { Text(if(tab==0) "GOOD EVENING" else "LUXSMS",color=Muted,fontSize=11.sp,letterSpacing=2.sp,fontWeight=FontWeight.SemiBold); Text(when(tab){0->"Your messages";1->"Contacts";else->"Sound studio"},fontSize=29.sp,fontWeight=FontWeight.Bold,color=Silver) }
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF526B80),Color(0xFF17222E)))),contentAlignment=Alignment.Center){ Text("L",fontWeight=FontWeight.Bold,color=Silver,fontSize=20.sp) }
                }
                Spacer(Modifier.height(20.dp))
                when(tab) {
                    0 -> {
                        SearchField(query,{query=it},"Search conversations")
                        Spacer(Modifier.height(10.dp))
                        GlassCard(Modifier.fillMaxWidth()) {
                            Text("ACTIVATE LUXSMS",fontSize=11.sp,letterSpacing=2.sp,color=Muted,fontWeight=FontWeight.Bold)
                            Text("Set LuxSMS as your default SMS app and grant access to read and send real messages.",fontSize=12.sp,color=Muted)
                            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick={requestAccess()}) { Text("Grant permissions") }
                                TextButton(onClick={ if(Build.VERSION.SDK_INT>=29){ val rm=context.getSystemService(RoleManager::class.java); if(rm.isRoleAvailable(RoleManager.ROLE_SMS)) roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_SMS)) else status="SMS role unavailable" } else status="Set default SMS app in Android settings" }) { Text("Set default") }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) { Text("RECENT",color=Muted,fontSize=11.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.weight(1f)); Text("${threads.size} THREADS",color=Muted,fontSize=10.sp) }
                        Spacer(Modifier.height(10.dp))
                        if(threads.isEmpty()) EmptyState("No messages yet","Your SMS conversations will appear here.",Icons.Default.Forum)
                        else LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=90.dp)) {
                            items(threads.filter { it.address.contains(query,true)||it.snippet.contains(query,true) }) { thread -> ThreadCard(thread) { selected=thread.address } }
                        }
                    }
                    1 -> {
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){ SearchField(query,{query=it},"Find a contact") }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){ Text("DEVICE CONTACTS",color=Muted,fontSize=11.sp,letterSpacing=2.sp); Spacer(Modifier.weight(1f)); TextButton(onClick={contacts=contactsRepo.all()}){Text("Refresh")} }
                        if(contacts.isEmpty()) EmptyState("Contacts unavailable","Allow Contacts access to browse your address book.",Icons.Default.Contacts)
                        else LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=90.dp)){ items(contacts.filter { it.name.contains(query,true)||it.phone.contains(query,true) }){ c -> ContactCard(c){ selected=c.phone } } }
                    }
                    else -> {
                        GlassCard(Modifier.fillMaxWidth()) {
                            Text("NOTIFICATION SOUND",color=Muted,fontSize=11.sp,letterSpacing=2.sp)
                            Spacer(Modifier.height(12.dp)); Text(soundUri?.lastPathSegment ?: "System default",fontSize=17.sp,fontWeight=FontWeight.SemiBold)
                            Text("Choose a custom audio file for LuxSMS previews. Android controls notification-channel sound after channel creation.",color=Muted,fontSize=12.sp)
                            Spacer(Modifier.height(14.dp)); Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                Button(onClick={soundPicker.launch(arrayOf("audio/mpeg","audio/wav","audio/ogg","audio/*"))}){Icon(Icons.Default.LibraryMusic,null); Spacer(Modifier.width(6.dp)); Text("Import sound")}
                                OutlinedButton(onClick={ if(soundUri!=null) try { MediaPlayer().apply { setDataSource(context,soundUri!!); setOnPreparedListener { it.start() }; prepareAsync() } } catch(e:Exception){status=e.message?:"Playback failed"} }){Text("Preview")}
                            }
                            Text("$status",color=Muted,fontSize=11.sp)
                        }
                        Spacer(Modifier.height(16.dp)); GlassCard(Modifier.fillMaxWidth()){ Text("PRIVACY FIRST",fontWeight=FontWeight.SemiBold); Spacer(Modifier.height(6.dp)); Text("Contacts and SMS remain on this device. LuxSMS does not upload your address book.",color=Muted,fontSize=13.sp) }
                    }
                }
            }
            if(selected==null) {
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal=22.dp, vertical=15.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xDD18232F)).padding(8.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                    NavItem("Messages",Icons.Default.Forum,tab==0){tab=0;query=""}; NavItem("Contacts",Icons.Default.People,tab==1){tab=1;query=""}; NavItem("Studio",Icons.Default.GraphicEq,tab==2){tab=2}
                }
                FloatingActionButton(onClick={tab=1;query=""},modifier=Modifier.align(Alignment.BottomEnd).padding(bottom=92.dp,end=22.dp),containerColor=Ice,contentColor=Obsidian){Icon(Icons.Default.Add,"New message")}
            }
        }
    }
}

private fun refreshData(context: Context, sms: SmsRepository, contacts: ContactsRepository, onThreads:(List<SmsThread>)->Unit,onContacts:(List<DeviceContact>)->Unit) {
    try { if(context.checkSelfPermission(Manifest.permission.READ_SMS)==android.content.pm.PackageManager.PERMISSION_GRANTED) onThreads(sms.threads()) } catch (_:Exception){}
    try { if(context.checkSelfPermission(Manifest.permission.READ_CONTACTS)==android.content.pm.PackageManager.PERMISSION_GRANTED) onContacts(contacts.all()) } catch (_:Exception){}
}

@Composable private fun ChatScreen(address:String,repo:SmsRepository,onBack:()->Unit) {
    val context=LocalContext.current; var messages by remember(address){ mutableStateOf(repo.messages(address)) }; var body by remember{mutableStateOf("")}; var error by remember{mutableStateOf("")}
    Column(Modifier.fillMaxSize().padding(horizontal=16.dp)) {
        Spacer(Modifier.height(18.dp)); Row(verticalAlignment=Alignment.CenterVertically){ IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,"Back",tint=Silver)}; Column(Modifier.weight(1f)){Text(address,fontWeight=FontWeight.Bold,fontSize=18.sp);Text("SMS conversation",color=Muted,fontSize=11.sp)}; Icon(Icons.Default.MoreHoriz,null,tint=Silver) }
        HorizontalDivider(color=Color.White.copy(alpha=.08f)); Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(),reverseLayout=false,contentPadding=PaddingValues(vertical=12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            items(messages){ msg -> Row(Modifier.fillMaxWidth(),horizontalArrangement=if(msg.type==2) Arrangement.End else Arrangement.Start){ Column(Modifier.widthIn(max=300.dp).clip(RoundedCornerShape(18.dp)).background(if(msg.type==2) Color(0xFF29465B) else Panel).padding(13.dp)){ Text(msg.body,color=Silver,fontSize=15.sp); Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(msg.date)),color=Muted,fontSize=10.sp,modifier=Modifier.align(Alignment.End)) } } }
        }
        if(error.isNotBlank()) Text(error,color=Color(0xFFFF9A9A),fontSize=12.sp)
        Row(Modifier.fillMaxWidth().padding(bottom=14.dp).clip(RoundedCornerShape(25.dp)).background(Panel).padding(8.dp),verticalAlignment=Alignment.CenterVertically){ BasicTextField(value=body,onValueChange={body=it},modifier=Modifier.weight(1f).padding(10.dp),textStyle=androidx.compose.ui.text.TextStyle(color=Silver,fontSize=15.sp),decorationBox={inner-> if(body.isEmpty()) Text("Message…",color=Muted);inner() }); IconButton(onClick={ try { repo.send(address,body);body="";messages=repo.messages(address);error="" } catch(e:Exception){error=e.message?:"Could not send SMS"} }){Icon(Icons.Default.Send,"Send",tint=Ice)} }
    }
}

@Composable private fun SearchField(value:String,onValue:(String)->Unit,hint:String){ Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Search,null,tint=Muted);Spacer(Modifier.width(10.dp));BasicTextField(value,onValue,Modifier.fillMaxWidth(),textStyle=androidx.compose.ui.text.TextStyle(color=Silver,fontSize=14.sp),decorationBox={inner->if(value.isEmpty())Text(hint,color=Muted);inner()})} }
@Composable private fun ThreadCard(t:SmsThread,onClick:()->Unit){ GlassCard(Modifier.fillMaxWidth().clickable(onClick=onClick)){ Row(verticalAlignment=Alignment.CenterVertically){ Avatar(t.name); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)){Text(t.name,fontWeight=FontWeight.SemiBold);Text(t.snippet,maxLines=1,color=Muted,fontSize=12.sp)}; Column(horizontalAlignment=Alignment.End){Text(DateFormat.getDateInstance(DateFormat.SHORT).format(Date(t.date)),fontSize=10.sp,color=Muted);if(t.unread>0) Box(Modifier.padding(top=5.dp).size(8.dp).clip(CircleShape).background(Ice))} } } }
@Composable private fun ContactCard(c:DeviceContact,onClick:()->Unit){ GlassCard(Modifier.fillMaxWidth().clickable(onClick=onClick)){Row(verticalAlignment=Alignment.CenterVertically){Avatar(c.name);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(c.name.ifBlank{c.phone},fontWeight=FontWeight.SemiBold);Text(c.phone,color=Muted,fontSize=12.sp)};Icon(Icons.Default.ChatBubbleOutline,null,tint=Ice)} } }
@Composable private fun Avatar(label:String){Box(Modifier.size(46.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF425D73),Color(0xFF182531)))),contentAlignment=Alignment.Center){Text(label.firstOrNull()?.uppercase()?:"?",color=Silver,fontWeight=FontWeight.Bold,fontSize=18.sp)} }
@Composable private fun GlassCard(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){Column(modifier.clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xCC263543),Color(0xAA111923)))).padding(16.dp),content=content)}
@Composable private fun EmptyState(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector){Column(Modifier.fillMaxWidth().padding(top=70.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=Muted,modifier=Modifier.size(38.dp));Spacer(Modifier.height(14.dp));Text(title,fontWeight=FontWeight.SemiBold,fontSize=17.sp);Text(subtitle,color=Muted,fontSize=12.sp)} }
@Composable private fun NavItem(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,active:Boolean,onClick:()->Unit){Column(Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick=onClick).padding(horizontal=17.dp,vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=if(active)Ice else Muted);Text(label,fontSize=10.sp,color=if(active)Silver else Muted)} }
