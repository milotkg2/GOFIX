import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { RouteReuseStrategy } from '@angular/router';

import { IonicModule, IonicRouteStrategy } from '@ionic/angular';

import { AppComponent } from './app.component';
import { AppRoutingModule } from './app-routing.module';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { ChatbotWidgetComponent } from './shared/chatbot-widget/chatbot-widget.component';
import { ChatNotificationBannerComponent } from './shared/chat-notification-banner/chat-notification-banner.component';
import { MobileSplashComponent } from './shared/mobile-splash/mobile-splash.component';

@NgModule({
  declarations: [
    AppComponent,
    ChatbotWidgetComponent,
    ChatNotificationBannerComponent,
    MobileSplashComponent,
  ],
  imports: [BrowserModule, FormsModule, IonicModule.forRoot(), AppRoutingModule],
  providers: [
    { provide: RouteReuseStrategy, useClass: IonicRouteStrategy },
    provideHttpClient(withInterceptors([authInterceptor])),
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}
