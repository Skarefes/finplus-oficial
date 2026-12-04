import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { Capacitor } from '@capacitor/core';
import { AppUpdate, AppUpdateAvailability, AppUpdateResultCode } from '@capawesome/capacitor-app-update';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  username = '';
  email = '';
  senha = '';
  modoCadastro = false;

  // signals: o Angular atualiza a tela sozinho quando o valor muda
  erro = signal('');
  carregando = signal(false);
  demorando = signal(false);
  mensagemEspera = signal("Conectando ao servidor...")

  private temporizadores: any[] = [];

  constructor(
    private auth: AuthService,
    private router: Router,
  ) {}

  alternarModo() {
    this.modoCadastro = !this.modoCadastro;
    this.erro.set('');
    this.username = '';
    this.senha = '';
  }

  enviar() {
    this.erro.set('');
    this.iniciarEspera();

    if (this.modoCadastro) {
      this.auth.cadastrar({
        username: this.username,
         email: this.email, 
         senha: this.senha }).subscribe({
        next: () => this.entrar(),
        error: () => {
          this.erro.set('Não foi possível criar a conta. Tente outro login.');
          this.pararEspera();
        },
      });
    } else {
      this.entrar();
    }
  }

  private entrar() {
    this.auth.login({ email: this.email, senha: this.senha }).subscribe({
      next: () => {
        this.pararEspera();
        this.router.navigate(['/']);
      },
      error: (e) => {
        // status 0 = nem chegou resposta (rede, servidor fora do ar)
        this.erro.set(
          e.status === 0
            ? 'Sem conexão com o servidor. Tente novamente.'
            : 'Login ou senha inválidos.',
        );
        this.pararEspera();
      },
    });
  }

  private iniciarEspera() {
    this.carregando.set(true);
    this.mensagemEspera.set('Conectando ao servidor...');
    this.temporizadores.forEach(clearTimeout);
    this.temporizadores = [
      setTimeout(() => this.mensagemEspera.set('O servidor esta acordando, pode levar um tempo.., espere por favor'), 4000),
      setTimeout(() => this.mensagemEspera.set("Quase lá! Só mais um instante..."), 30000),
    ];
  }

  private pararEspera() {
    this.temporizadores.forEach(clearTimeout);
    this.carregando.set(false);
  }

  //Metodo que verifica atualizações
  async ngOnInit(){
    await this.verificarAtualizacao();
  }

  private async verificarAtualizacao(){
    //navegador nao entra nisso
    if (!Capacitor.isNativePlatform()) return;

    try{
      //Agr ver com o google play se tem uma nova versão
      const info = await AppUpdate.getAppUpdateInfo();

      //Caso nao tenha atualizacao
      if(info.updateAvailability !== AppUpdateAvailability.UPDATE_AVAILABLE) return;

      //Se o google permite a atualizacao imediata, abre a tela para isso
      if(info.immediateUpdateAllowed){
        const resultado = await AppUpdate.performImmediateUpdate();
        if(resultado.code !== AppUpdateResultCode.OK){
          console.warn('Atualização não concluída: ', resultado.code)
        }
      } else {
        // o Plano B, leva a pessoa até a pagina da play store para atualizar
        await AppUpdate.openAppStore();
      }

    }catch (e){
      //Se der erro, nao prejudica o funcionamento do app
      console.error('Falha na verificação de atualização', e)
    }
  }
}