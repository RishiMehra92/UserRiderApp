package com.inride.client;

import com.inride.client.core.di.NetworkModule;
import com.inride.client.core.di.RepositoryModule;
import com.inride.client.presentation.activity.SaveLocationActivity_GeneratedInjector;
import com.inride.client.presentation.addplace.AddPlaceActivity_GeneratedInjector;
import com.inride.client.presentation.addplace.AddPlaceViewModel_HiltModules;
import com.inride.client.presentation.arriving.ArrvingDriverActivity_GeneratedInjector;
import com.inride.client.presentation.arriving.di.ArrivingModule;
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel_HiltModules;
import com.inride.client.presentation.auth.account.AccountActivity_GeneratedInjector;
import com.inride.client.presentation.auth.account.AccountViewModel_HiltModules;
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageActivity_GeneratedInjector;
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageViewModel_HiltModules;
import com.inride.client.presentation.auth.account.editaccount.EditAccountActivity_GeneratedInjector;
import com.inride.client.presentation.auth.account.editaccount.EditAccountViewModel_HiltModules;
import com.inride.client.presentation.auth.location.LocationPermissionActivity_GeneratedInjector;
import com.inride.client.presentation.auth.login.ChooseLoginActivity_GeneratedInjector;
import com.inride.client.presentation.auth.login.ChooseLoginViewModel_HiltModules;
import com.inride.client.presentation.auth.login.LoginMobileActivity_GeneratedInjector;
import com.inride.client.presentation.auth.login.LoginMobileViewModel_HiltModules;
import com.inride.client.presentation.auth.otp.OTPConfirmScreen_GeneratedInjector;
import com.inride.client.presentation.auth.otp.OTPConfirmViewModel_HiltModules;
import com.inride.client.presentation.auth.signup.SignupEmailActivity_GeneratedInjector;
import com.inride.client.presentation.auth.signup.SignupEmailViewModel_HiltModules;
import com.inride.client.presentation.auth.signup.SignupNameActivity_GeneratedInjector;
import com.inride.client.presentation.auth.splash.SplashScreenActivity_GeneratedInjector;
import com.inride.client.presentation.auth.splash.SplashViewModel_HiltModules;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailActivity_GeneratedInjector;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailViewModel_HiltModules;
import com.inride.client.presentation.changelocation.ChangeDropLocationActivity_GeneratedInjector;
import com.inride.client.presentation.changelocation.ChangeLocationViewModel_HiltModules;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivity_GeneratedInjector;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupViewModel_HiltModules;
import com.inride.client.presentation.changelocation.PickupDropAddSelectActivity_GeneratedInjector;
import com.inride.client.presentation.help.GetHelpActivity_GeneratedInjector;
import com.inride.client.presentation.help.ReportIssueVoiceActivity_GeneratedInjector;
import com.inride.client.presentation.home.HomeActivity_GeneratedInjector;
import com.inride.client.presentation.home.HomeViewModel_HiltModules;
import com.inride.client.presentation.lookingfordriver.LookingForDriverActivity_GeneratedInjector;
import com.inride.client.presentation.lookingfordriver.LookingForDriverViewModel_HiltModules;
import com.inride.client.presentation.notification.NotificationCenterActivity_GeneratedInjector;
import com.inride.client.presentation.offeryourfare.OfferYourFareActivity_GeneratedInjector;
import com.inride.client.presentation.placepicker.ConfirmPickupPickerActivity_GeneratedInjector;
import com.inride.client.presentation.placepicker.ConfirmPickupViewModel_HiltModules;
import com.inride.client.presentation.placepicker.PlacePickerActivity_GeneratedInjector;
import com.inride.client.presentation.placepicker.PlacePickerViewModel_HiltModules;
import com.inride.client.presentation.promocode.EnterPromocodeActivity_GeneratedInjector;
import com.inride.client.presentation.promocode.EnterPromocodeViewModel_HiltModules;
import com.inride.client.presentation.promotion.PromotionActivity_GeneratedInjector;
import com.inride.client.presentation.promotion.PromotionDescriptionActivity_GeneratedInjector;
import com.inride.client.presentation.promotion.PromotionDetailActivity_GeneratedInjector;
import com.inride.client.presentation.rating.RatingScreenActivity_GeneratedInjector;
import com.inride.client.presentation.rating.RatingViewModel_HiltModules;
import com.inride.client.presentation.ridehistory.MyScheduleRideFragmentNew_GeneratedInjector;
import com.inride.client.presentation.ridehistory.RideDetailActivity_GeneratedInjector;
import com.inride.client.presentation.ridehistory.RideHistoryViewModel_HiltModules;
import com.inride.client.presentation.ridehistory.RideTransactionsActivity_GeneratedInjector;
import com.inride.client.presentation.ridehistory.RideTransactionsFragmentNew_GeneratedInjector;
import com.inride.client.presentation.ridehistory.ScheduleRideDetailsActivity_GeneratedInjector;
import com.inride.client.presentation.rideissuesupport.RideCancelIssueActivity_GeneratedInjector;
import com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel_HiltModules;
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivity_GeneratedInjector;
import com.inride.client.presentation.savedlocation.SavedLocationActivity_GeneratedInjector;
import com.inride.client.presentation.savedlocation.SavedLocationViewModel_HiltModules;
import com.inride.client.presentation.savedplace.AddSavedPlaceActivity_GeneratedInjector;
import com.inride.client.presentation.savedplace.AddSavedPlaceViewModel_HiltModules;
import com.inride.client.presentation.schedule.ScheduleConfirmRequestActivity_GeneratedInjector;
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivity_GeneratedInjector;
import com.inride.client.presentation.schedule.ScheduleViewModel_HiltModules;
import com.inride.client.presentation.startbid.StartBidActivity_GeneratedInjector;
import com.inride.client.presentation.startbid.StartBidViewModel_HiltModules;
import com.inride.client.presentation.support.SupportRideIssuesActivity_GeneratedInjector;
import com.inride.client.presentation.supportchat.SupportChatActivity_GeneratedInjector;
import com.inride.client.presentation.supportchat.SupportChatViewModel_HiltModules;
import com.inride.client.presentation.ticket.TicketActivity_GeneratedInjector;
import com.inride.client.presentation.ticket.TicketDetailsActivity_GeneratedInjector;
import com.inride.client.presentation.ticket.TicketListActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.AccessContactActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.AddCardsActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.AddFundsActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.AddNotesActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.BankWithdrawalActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.MoneyTransferSuccessActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.PayActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.PayoutHistoryActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.RechargeWalletActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.RequestPayoutActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.SendCreditActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.TransferHistoryActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.WalletBalanceActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.WalletTransactionActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.WebViewAddCardActivity_GeneratedInjector;
import com.inride.client.presentation.wallet.viewmodel.WalletViewModel_HiltModules;
import com.inride.client.presentation.webview.TermaConditionActivity_GeneratedInjector;
import com.inride.client.presentation.webview.WebViewActivity_GeneratedInjector;
import com.inride.client.presentation.webview.WebViewInvoiceActivity_GeneratedInjector;
import dagger.Binds;
import dagger.Component;
import dagger.Module;
import dagger.Subcomponent;
import dagger.hilt.android.components.ActivityComponent;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.components.FragmentComponent;
import dagger.hilt.android.components.ServiceComponent;
import dagger.hilt.android.components.ViewComponent;
import dagger.hilt.android.components.ViewModelComponent;
import dagger.hilt.android.components.ViewWithFragmentComponent;
import dagger.hilt.android.flags.FragmentGetContextFix;
import dagger.hilt.android.flags.HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.HiltViewModelFactory;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_DefaultViewModelFactories_ActivityModule;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_HiltViewModelFactory_ActivityCreatorEntryPoint;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_HiltViewModelFactory_ViewModelModule;
import dagger.hilt.android.internal.managers.ActivityComponentManager;
import dagger.hilt.android.internal.managers.FragmentComponentManager;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedLifecycleEntryPoint;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_LifecycleModule;
import dagger.hilt.android.internal.managers.ServiceComponentManager;
import dagger.hilt.android.internal.managers.ViewComponentManager;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.HiltWrapper_ActivityModule;
import dagger.hilt.android.scopes.ActivityRetainedScoped;
import dagger.hilt.android.scopes.ActivityScoped;
import dagger.hilt.android.scopes.FragmentScoped;
import dagger.hilt.android.scopes.ServiceScoped;
import dagger.hilt.android.scopes.ViewModelScoped;
import dagger.hilt.android.scopes.ViewScoped;
import dagger.hilt.components.SingletonComponent;
import dagger.hilt.internal.GeneratedComponent;
import dagger.hilt.migration.DisableInstallInCheck;
import javax.annotation.processing.Generated;
import javax.inject.Singleton;

@Generated("dagger.hilt.processor.internal.root.RootProcessor")
public final class InRideApplication_HiltComponents {
  private InRideApplication_HiltComponents() {
  }

  @Module(
      subcomponents = ServiceC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ServiceCBuilderModule {
    @Binds
    ServiceComponentBuilder bind(ServiceC.Builder builder);
  }

  @Module(
      subcomponents = ActivityRetainedC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ActivityRetainedCBuilderModule {
    @Binds
    ActivityRetainedComponentBuilder bind(ActivityRetainedC.Builder builder);
  }

  @Module(
      subcomponents = ActivityC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ActivityCBuilderModule {
    @Binds
    ActivityComponentBuilder bind(ActivityC.Builder builder);
  }

  @Module(
      subcomponents = ViewModelC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewModelCBuilderModule {
    @Binds
    ViewModelComponentBuilder bind(ViewModelC.Builder builder);
  }

  @Module(
      subcomponents = ViewC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewCBuilderModule {
    @Binds
    ViewComponentBuilder bind(ViewC.Builder builder);
  }

  @Module(
      subcomponents = FragmentC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface FragmentCBuilderModule {
    @Binds
    FragmentComponentBuilder bind(FragmentC.Builder builder);
  }

  @Module(
      subcomponents = ViewWithFragmentC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewWithFragmentCBuilderModule {
    @Binds
    ViewWithFragmentComponentBuilder bind(ViewWithFragmentC.Builder builder);
  }

  @Component(
      modules = {
          ApplicationContextModule.class,
          ArrivingModule.class,
          HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule.class,
          ActivityRetainedCBuilderModule.class,
          ServiceCBuilderModule.class,
          NetworkModule.class,
          RepositoryModule.class
      }
  )
  @Singleton
  public abstract static class SingletonC implements InRideApplication_GeneratedInjector,
      FragmentGetContextFix.FragmentGetContextFixEntryPoint,
      HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint,
      ServiceComponentManager.ServiceComponentBuilderEntryPoint,
      SingletonComponent,
      GeneratedComponent {
  }

  @Subcomponent
  @ServiceScoped
  public abstract static class ServiceC implements ServiceComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ServiceComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          AccountViewModel_HiltModules.KeyModule.class,
          AddPlaceViewModel_HiltModules.KeyModule.class,
          AddSavedPlaceViewModel_HiltModules.KeyModule.class,
          ArrivingDriverViewModel_HiltModules.KeyModule.class,
          ChangeLanguageViewModel_HiltModules.KeyModule.class,
          ChangeLocationViewModel_HiltModules.KeyModule.class,
          ChooseLoginViewModel_HiltModules.KeyModule.class,
          ConfirmPickupViewModel_HiltModules.KeyModule.class,
          EditAccountViewModel_HiltModules.KeyModule.class,
          EditLocationSearchPickupViewModel_HiltModules.KeyModule.class,
          EnterPromocodeViewModel_HiltModules.KeyModule.class,
          HiltWrapper_ActivityRetainedComponentManager_LifecycleModule.class,
          HomeViewModel_HiltModules.KeyModule.class,
          ActivityCBuilderModule.class,
          ViewModelCBuilderModule.class,
          LoginMobileViewModel_HiltModules.KeyModule.class,
          LookingForDriverViewModel_HiltModules.KeyModule.class,
          OTPConfirmViewModel_HiltModules.KeyModule.class,
          PlacePickerViewModel_HiltModules.KeyModule.class,
          RatingViewModel_HiltModules.KeyModule.class,
          RideHistoryViewModel_HiltModules.KeyModule.class,
          RideIssueSupportViewModel_HiltModules.KeyModule.class,
          SavedLocationViewModel_HiltModules.KeyModule.class,
          ScheduleViewModel_HiltModules.KeyModule.class,
          SignupEmailViewModel_HiltModules.KeyModule.class,
          SplashViewModel_HiltModules.KeyModule.class,
          StartBidViewModel_HiltModules.KeyModule.class,
          SupportChatViewModel_HiltModules.KeyModule.class,
          VerifyEmailViewModel_HiltModules.KeyModule.class,
          WalletViewModel_HiltModules.KeyModule.class
      }
  )
  @ActivityRetainedScoped
  public abstract static class ActivityRetainedC implements ActivityRetainedComponent,
      ActivityComponentManager.ActivityComponentBuilderEntryPoint,
      HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedLifecycleEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ActivityRetainedComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          HiltWrapper_ActivityModule.class,
          HiltWrapper_DefaultViewModelFactories_ActivityModule.class,
          FragmentCBuilderModule.class,
          ViewCBuilderModule.class
      }
  )
  @ActivityScoped
  public abstract static class ActivityC implements SaveLocationActivity_GeneratedInjector,
      AddPlaceActivity_GeneratedInjector,
      ArrvingDriverActivity_GeneratedInjector,
      AccountActivity_GeneratedInjector,
      ChangeLanguageActivity_GeneratedInjector,
      EditAccountActivity_GeneratedInjector,
      LocationPermissionActivity_GeneratedInjector,
      ChooseLoginActivity_GeneratedInjector,
      LoginMobileActivity_GeneratedInjector,
      OTPConfirmScreen_GeneratedInjector,
      SignupEmailActivity_GeneratedInjector,
      SignupNameActivity_GeneratedInjector,
      SplashScreenActivity_GeneratedInjector,
      VerifyEmailActivity_GeneratedInjector,
      ChangeDropLocationActivity_GeneratedInjector,
      EditLocationSearchPickupPlaceActivity_GeneratedInjector,
      PickupDropAddSelectActivity_GeneratedInjector,
      GetHelpActivity_GeneratedInjector,
      ReportIssueVoiceActivity_GeneratedInjector,
      HomeActivity_GeneratedInjector,
      LookingForDriverActivity_GeneratedInjector,
      NotificationCenterActivity_GeneratedInjector,
      OfferYourFareActivity_GeneratedInjector,
      ConfirmPickupPickerActivity_GeneratedInjector,
      PlacePickerActivity_GeneratedInjector,
      EnterPromocodeActivity_GeneratedInjector,
      PromotionActivity_GeneratedInjector,
      PromotionDescriptionActivity_GeneratedInjector,
      PromotionDetailActivity_GeneratedInjector,
      RatingScreenActivity_GeneratedInjector,
      RideDetailActivity_GeneratedInjector,
      RideTransactionsActivity_GeneratedInjector,
      ScheduleRideDetailsActivity_GeneratedInjector,
      RideCancelIssueActivity_GeneratedInjector,
      RideSuccessIssueSupportActivity_GeneratedInjector,
      SavedLocationActivity_GeneratedInjector,
      AddSavedPlaceActivity_GeneratedInjector,
      ScheduleConfirmRequestActivity_GeneratedInjector,
      ScheduleSearchPickupPlaceActivity_GeneratedInjector,
      StartBidActivity_GeneratedInjector,
      SupportRideIssuesActivity_GeneratedInjector,
      SupportChatActivity_GeneratedInjector,
      TicketActivity_GeneratedInjector,
      TicketDetailsActivity_GeneratedInjector,
      TicketListActivity_GeneratedInjector,
      AccessContactActivity_GeneratedInjector,
      AddCardsActivity_GeneratedInjector,
      AddDifferenceWalletActivity_GeneratedInjector,
      AddFundsActivity_GeneratedInjector,
      AddNotesActivity_GeneratedInjector,
      BankWithdrawalActivity_GeneratedInjector,
      MoneyTransferSuccessActivity_GeneratedInjector,
      PayActivity_GeneratedInjector,
      PayoutHistoryActivity_GeneratedInjector,
      RechargeWalletActivity_GeneratedInjector,
      RequestPayoutActivity_GeneratedInjector,
      SendCreditActivity_GeneratedInjector,
      TransferHistoryActivity_GeneratedInjector,
      WalletBalanceActivity_GeneratedInjector,
      WalletTransactionActivity_GeneratedInjector,
      WebViewAddCardActivity_GeneratedInjector,
      TermaConditionActivity_GeneratedInjector,
      WebViewActivity_GeneratedInjector,
      WebViewInvoiceActivity_GeneratedInjector,
      ActivityComponent,
      DefaultViewModelFactories.ActivityEntryPoint,
      HiltWrapper_HiltViewModelFactory_ActivityCreatorEntryPoint,
      FragmentComponentManager.FragmentComponentBuilderEntryPoint,
      ViewComponentManager.ViewComponentBuilderEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ActivityComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          AccountViewModel_HiltModules.BindsModule.class,
          AddPlaceViewModel_HiltModules.BindsModule.class,
          AddSavedPlaceViewModel_HiltModules.BindsModule.class,
          ArrivingDriverViewModel_HiltModules.BindsModule.class,
          ChangeLanguageViewModel_HiltModules.BindsModule.class,
          ChangeLocationViewModel_HiltModules.BindsModule.class,
          ChooseLoginViewModel_HiltModules.BindsModule.class,
          ConfirmPickupViewModel_HiltModules.BindsModule.class,
          EditAccountViewModel_HiltModules.BindsModule.class,
          EditLocationSearchPickupViewModel_HiltModules.BindsModule.class,
          EnterPromocodeViewModel_HiltModules.BindsModule.class,
          HiltWrapper_HiltViewModelFactory_ViewModelModule.class,
          HomeViewModel_HiltModules.BindsModule.class,
          LoginMobileViewModel_HiltModules.BindsModule.class,
          LookingForDriverViewModel_HiltModules.BindsModule.class,
          OTPConfirmViewModel_HiltModules.BindsModule.class,
          PlacePickerViewModel_HiltModules.BindsModule.class,
          RatingViewModel_HiltModules.BindsModule.class,
          RideHistoryViewModel_HiltModules.BindsModule.class,
          RideIssueSupportViewModel_HiltModules.BindsModule.class,
          SavedLocationViewModel_HiltModules.BindsModule.class,
          ScheduleViewModel_HiltModules.BindsModule.class,
          SignupEmailViewModel_HiltModules.BindsModule.class,
          SplashViewModel_HiltModules.BindsModule.class,
          StartBidViewModel_HiltModules.BindsModule.class,
          SupportChatViewModel_HiltModules.BindsModule.class,
          VerifyEmailViewModel_HiltModules.BindsModule.class,
          WalletViewModel_HiltModules.BindsModule.class
      }
  )
  @ViewModelScoped
  public abstract static class ViewModelC implements ViewModelComponent,
      HiltViewModelFactory.ViewModelFactoriesEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewModelComponentBuilder {
    }
  }

  @Subcomponent
  @ViewScoped
  public abstract static class ViewC implements ViewComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewComponentBuilder {
    }
  }

  @Subcomponent(
      modules = ViewWithFragmentCBuilderModule.class
  )
  @FragmentScoped
  public abstract static class FragmentC implements MyScheduleRideFragmentNew_GeneratedInjector,
      RideTransactionsFragmentNew_GeneratedInjector,
      FragmentComponent,
      DefaultViewModelFactories.FragmentEntryPoint,
      ViewComponentManager.ViewWithFragmentComponentBuilderEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends FragmentComponentBuilder {
    }
  }

  @Subcomponent
  @ViewScoped
  public abstract static class ViewWithFragmentC implements ViewWithFragmentComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewWithFragmentComponentBuilder {
    }
  }
}
