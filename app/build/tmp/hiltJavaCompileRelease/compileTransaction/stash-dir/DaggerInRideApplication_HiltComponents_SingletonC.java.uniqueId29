package com.inride.client;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.inride.client.core.di.NetworkModule;
import com.inride.client.core.di.NetworkModule_ProvideApiServiceNewFactory;
import com.inride.client.core.di.NetworkModule_ProvideGoogleMapsApiServiceFactory;
import com.inride.client.core.di.NetworkModule_ProvideGoogleMapsRetrofitFactory;
import com.inride.client.core.di.NetworkModule_ProvideOkHttpClientFactory;
import com.inride.client.core.di.NetworkModule_ProvideOpenStreetApiServiceFactory;
import com.inride.client.core.di.NetworkModule_ProvideOpenStreetRetrofitFactory;
import com.inride.client.core.di.NetworkModule_ProvidePolylineApiServiceFactory;
import com.inride.client.core.di.NetworkModule_ProvidePolylineRetrofitFactory;
import com.inride.client.core.di.RepositoryModule;
import com.inride.client.core.di.RepositoryModule_ProvideAccountRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideAddPlaceRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideChangeLanguageRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideChangeLocationRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideChooseLoginRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideEditAccountRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideEnterPromocodeRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideHomeRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideLoginMobileRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideOTPConfirmRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvidePlacePickerRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideRatingRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideRideHistoryRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideRideIssueSupportRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideSavedLocationRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideScheduleRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideSignupRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideSplashRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideStartBidRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideSupportChatRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideVerifyEmailRepositoryFactory;
import com.inride.client.core.di.RepositoryModule_ProvideWalletRepositoryFactory;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.remote.PolylineApiService;
import com.inride.client.data.repository.AccountRepository;
import com.inride.client.data.repository.AddPlaceRepository;
import com.inride.client.data.repository.ChangeLanguageRepository;
import com.inride.client.data.repository.ChangeLocationRepository;
import com.inride.client.data.repository.ChooseLoginRepository;
import com.inride.client.data.repository.EditAccountRepository;
import com.inride.client.data.repository.EnterPromocodeRepository;
import com.inride.client.data.repository.HomeRepository;
import com.inride.client.data.repository.LoginMobileRepository;
import com.inride.client.data.repository.OTPConfirmRepository;
import com.inride.client.data.repository.PlacePickerRepository;
import com.inride.client.data.repository.RatingRepository;
import com.inride.client.data.repository.RideHistoryRepository;
import com.inride.client.data.repository.RideIssueSupportRepository;
import com.inride.client.data.repository.SavedLocationRepository;
import com.inride.client.data.repository.SavedPlaceSearchRepository;
import com.inride.client.data.repository.ScheduleRepository;
import com.inride.client.data.repository.SignupRepository;
import com.inride.client.data.repository.SplashRepositoryNew;
import com.inride.client.data.repository.StartBidRepository;
import com.inride.client.data.repository.SupportChatRepository;
import com.inride.client.data.repository.VerifyEmailRepository;
import com.inride.client.data.repository.WalletRepository;
import com.inride.client.presentation.activity.SaveLocationActivity;
import com.inride.client.presentation.addplace.AddPlaceActivity;
import com.inride.client.presentation.addplace.AddPlaceViewModel;
import com.inride.client.presentation.addplace.AddPlaceViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.arriving.ArrvingDriverActivity;
import com.inride.client.presentation.arriving.di.ArrivingModule;
import com.inride.client.presentation.arriving.di.ArrivingModule_ProvideArrivingDriverRepositoryFactory;
import com.inride.client.presentation.arriving.repository.ArrivingDriverRepository;
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel;
import com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.account.AccountActivity;
import com.inride.client.presentation.auth.account.AccountViewModel;
import com.inride.client.presentation.auth.account.AccountViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageActivity;
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageViewModel;
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.account.editaccount.EditAccountActivity;
import com.inride.client.presentation.auth.account.editaccount.EditAccountViewModel;
import com.inride.client.presentation.auth.account.editaccount.EditAccountViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.location.LocationPermissionActivity;
import com.inride.client.presentation.auth.login.ChooseLoginActivity;
import com.inride.client.presentation.auth.login.ChooseLoginViewModel;
import com.inride.client.presentation.auth.login.ChooseLoginViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.login.LoginMobileActivity;
import com.inride.client.presentation.auth.login.LoginMobileViewModel;
import com.inride.client.presentation.auth.login.LoginMobileViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.otp.OTPConfirmScreen;
import com.inride.client.presentation.auth.otp.OTPConfirmViewModel;
import com.inride.client.presentation.auth.otp.OTPConfirmViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.signup.SignupEmailActivity;
import com.inride.client.presentation.auth.signup.SignupEmailViewModel;
import com.inride.client.presentation.auth.signup.SignupEmailViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.signup.SignupNameActivity;
import com.inride.client.presentation.auth.splash.SplashScreenActivity;
import com.inride.client.presentation.auth.splash.SplashScreenActivity_MembersInjector;
import com.inride.client.presentation.auth.splash.SplashViewModel;
import com.inride.client.presentation.auth.splash.SplashViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailActivity;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailViewModel;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.changelocation.ChangeDropLocationActivity;
import com.inride.client.presentation.changelocation.ChangeLocationViewModel;
import com.inride.client.presentation.changelocation.ChangeLocationViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivity;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupViewModel;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.changelocation.PickupDropAddSelectActivity;
import com.inride.client.presentation.help.GetHelpActivity;
import com.inride.client.presentation.help.ReportIssueVoiceActivity;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.presentation.home.HomeViewModel;
import com.inride.client.presentation.home.HomeViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.lookingfordriver.LookingForDriverActivity;
import com.inride.client.presentation.lookingfordriver.LookingForDriverViewModel;
import com.inride.client.presentation.lookingfordriver.LookingForDriverViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.notification.NotificationCenterActivity;
import com.inride.client.presentation.offeryourfare.OfferYourFareActivity;
import com.inride.client.presentation.placepicker.ConfirmPickupPickerActivity;
import com.inride.client.presentation.placepicker.ConfirmPickupViewModel;
import com.inride.client.presentation.placepicker.ConfirmPickupViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.placepicker.PlacePickerActivity;
import com.inride.client.presentation.placepicker.PlacePickerViewModel;
import com.inride.client.presentation.placepicker.PlacePickerViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.promocode.EnterPromocodeActivity;
import com.inride.client.presentation.promocode.EnterPromocodeViewModel;
import com.inride.client.presentation.promocode.EnterPromocodeViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.promotion.PromotionActivity;
import com.inride.client.presentation.promotion.PromotionDescriptionActivity;
import com.inride.client.presentation.promotion.PromotionDetailActivity;
import com.inride.client.presentation.rating.RatingScreenActivity;
import com.inride.client.presentation.rating.RatingViewModel;
import com.inride.client.presentation.rating.RatingViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.ridehistory.MyScheduleRideFragmentNew;
import com.inride.client.presentation.ridehistory.RideDetailActivity;
import com.inride.client.presentation.ridehistory.RideHistoryViewModel;
import com.inride.client.presentation.ridehistory.RideHistoryViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.ridehistory.RideTransactionsActivity;
import com.inride.client.presentation.ridehistory.RideTransactionsFragmentNew;
import com.inride.client.presentation.ridehistory.ScheduleRideDetailsActivity;
import com.inride.client.presentation.rideissuesupport.RideCancelIssueActivity;
import com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel;
import com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivity;
import com.inride.client.presentation.savedlocation.SavedLocationActivity;
import com.inride.client.presentation.savedlocation.SavedLocationViewModel;
import com.inride.client.presentation.savedlocation.SavedLocationViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.savedplace.AddSavedPlaceActivity;
import com.inride.client.presentation.savedplace.AddSavedPlaceActivity_MembersInjector;
import com.inride.client.presentation.savedplace.AddSavedPlaceViewModel;
import com.inride.client.presentation.savedplace.AddSavedPlaceViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.schedule.ScheduleConfirmRequestActivity;
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivity;
import com.inride.client.presentation.schedule.ScheduleViewModel;
import com.inride.client.presentation.schedule.ScheduleViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.startbid.StartBidActivity;
import com.inride.client.presentation.startbid.StartBidViewModel;
import com.inride.client.presentation.startbid.StartBidViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.support.SupportRideIssuesActivity;
import com.inride.client.presentation.supportchat.SupportChatActivity;
import com.inride.client.presentation.supportchat.SupportChatViewModel;
import com.inride.client.presentation.supportchat.SupportChatViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.ticket.TicketActivity;
import com.inride.client.presentation.ticket.TicketDetailsActivity;
import com.inride.client.presentation.ticket.TicketListActivity;
import com.inride.client.presentation.wallet.AccessContactActivity;
import com.inride.client.presentation.wallet.AddCardsActivity;
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity;
import com.inride.client.presentation.wallet.AddFundsActivity;
import com.inride.client.presentation.wallet.AddNotesActivity;
import com.inride.client.presentation.wallet.BankWithdrawalActivity;
import com.inride.client.presentation.wallet.MoneyTransferSuccessActivity;
import com.inride.client.presentation.wallet.PayActivity;
import com.inride.client.presentation.wallet.PayoutHistoryActivity;
import com.inride.client.presentation.wallet.RechargeWalletActivity;
import com.inride.client.presentation.wallet.RequestPayoutActivity;
import com.inride.client.presentation.wallet.SendCreditActivity;
import com.inride.client.presentation.wallet.TransferHistoryActivity;
import com.inride.client.presentation.wallet.WalletBalanceActivity;
import com.inride.client.presentation.wallet.WalletTransactionActivity;
import com.inride.client.presentation.wallet.WebViewAddCardActivity;
import com.inride.client.presentation.wallet.viewmodel.WalletViewModel;
import com.inride.client.presentation.wallet.viewmodel.WalletViewModel_HiltModules_KeyModule_ProvideFactory;
import com.inride.client.presentation.webview.TermaConditionActivity;
import com.inride.client.presentation.webview.WebViewActivity;
import com.inride.client.presentation.webview.WebViewInvoiceActivity;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.flags.HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.Preconditions;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;

@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class DaggerInRideApplication_HiltComponents_SingletonC {
  private DaggerInRideApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    /**
     * @deprecated This module is declared, but an instance is not used in the component. This method is a no-op. For more, see https://dagger.dev/unused-modules.
     */
    @Deprecated
    public Builder arrivingModule(ArrivingModule arrivingModule) {
      Preconditions.checkNotNull(arrivingModule);
      return this;
    }

    /**
     * @deprecated This module is declared, but an instance is not used in the component. This method is a no-op. For more, see https://dagger.dev/unused-modules.
     */
    @Deprecated
    public Builder hiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule(
        HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule hiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule) {
      Preconditions.checkNotNull(hiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule);
      return this;
    }

    /**
     * @deprecated This module is declared, but an instance is not used in the component. This method is a no-op. For more, see https://dagger.dev/unused-modules.
     */
    @Deprecated
    public Builder networkModule(NetworkModule networkModule) {
      Preconditions.checkNotNull(networkModule);
      return this;
    }

    /**
     * @deprecated This module is declared, but an instance is not used in the component. This method is a no-op. For more, see https://dagger.dev/unused-modules.
     */
    @Deprecated
    public Builder repositoryModule(RepositoryModule repositoryModule) {
      Preconditions.checkNotNull(repositoryModule);
      return this;
    }

    public InRideApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements InRideApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public InRideApplication_HiltComponents.ActivityRetainedC build() {
      return new ActivityRetainedCImpl(singletonCImpl);
    }
  }

  private static final class ActivityCBuilder implements InRideApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements InRideApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements InRideApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements InRideApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements InRideApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements InRideApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public InRideApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends InRideApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends InRideApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public void injectMyScheduleRideFragmentNew(MyScheduleRideFragmentNew arg0) {
    }

    @Override
    public void injectRideTransactionsFragmentNew(RideTransactionsFragmentNew arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends InRideApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends InRideApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectSaveLocationActivity(SaveLocationActivity arg0) {
    }

    @Override
    public void injectAddPlaceActivity(AddPlaceActivity arg0) {
    }

    @Override
    public void injectArrvingDriverActivity(ArrvingDriverActivity arg0) {
    }

    @Override
    public void injectAccountActivity(AccountActivity arg0) {
    }

    @Override
    public void injectChangeLanguageActivity(ChangeLanguageActivity arg0) {
    }

    @Override
    public void injectEditAccountActivity(EditAccountActivity arg0) {
    }

    @Override
    public void injectLocationPermissionActivity(LocationPermissionActivity arg0) {
    }

    @Override
    public void injectChooseLoginActivity(ChooseLoginActivity arg0) {
    }

    @Override
    public void injectLoginMobileActivity(LoginMobileActivity arg0) {
    }

    @Override
    public void injectOTPConfirmScreen(OTPConfirmScreen arg0) {
    }

    @Override
    public void injectSignupEmailActivity(SignupEmailActivity arg0) {
    }

    @Override
    public void injectSignupNameActivity(SignupNameActivity arg0) {
    }

    @Override
    public void injectSplashScreenActivity(SplashScreenActivity arg0) {
      injectSplashScreenActivity2(arg0);
    }

    @Override
    public void injectVerifyEmailActivity(VerifyEmailActivity arg0) {
    }

    @Override
    public void injectChangeDropLocationActivity(ChangeDropLocationActivity arg0) {
    }

    @Override
    public void injectEditLocationSearchPickupPlaceActivity(
        EditLocationSearchPickupPlaceActivity arg0) {
    }

    @Override
    public void injectPickupDropAddSelectActivity(PickupDropAddSelectActivity arg0) {
    }

    @Override
    public void injectGetHelpActivity(GetHelpActivity arg0) {
    }

    @Override
    public void injectReportIssueVoiceActivity(ReportIssueVoiceActivity arg0) {
    }

    @Override
    public void injectHomeActivity(HomeActivity arg0) {
    }

    @Override
    public void injectLookingForDriverActivity(LookingForDriverActivity arg0) {
    }

    @Override
    public void injectNotificationCenterActivity(NotificationCenterActivity arg0) {
    }

    @Override
    public void injectOfferYourFareActivity(OfferYourFareActivity arg0) {
    }

    @Override
    public void injectConfirmPickupPickerActivity(ConfirmPickupPickerActivity arg0) {
    }

    @Override
    public void injectPlacePickerActivity(PlacePickerActivity arg0) {
    }

    @Override
    public void injectEnterPromocodeActivity(EnterPromocodeActivity arg0) {
    }

    @Override
    public void injectPromotionActivity(PromotionActivity arg0) {
    }

    @Override
    public void injectPromotionDescriptionActivity(PromotionDescriptionActivity arg0) {
    }

    @Override
    public void injectPromotionDetailActivity(PromotionDetailActivity arg0) {
    }

    @Override
    public void injectRatingScreenActivity(RatingScreenActivity arg0) {
    }

    @Override
    public void injectRideDetailActivity(RideDetailActivity arg0) {
    }

    @Override
    public void injectRideTransactionsActivity(RideTransactionsActivity arg0) {
    }

    @Override
    public void injectScheduleRideDetailsActivity(ScheduleRideDetailsActivity arg0) {
    }

    @Override
    public void injectRideCancelIssueActivity(RideCancelIssueActivity arg0) {
    }

    @Override
    public void injectRideSuccessIssueSupportActivity(RideSuccessIssueSupportActivity arg0) {
    }

    @Override
    public void injectSavedLocationActivity(SavedLocationActivity arg0) {
    }

    @Override
    public void injectAddSavedPlaceActivity(AddSavedPlaceActivity arg0) {
      injectAddSavedPlaceActivity2(arg0);
    }

    @Override
    public void injectScheduleConfirmRequestActivity(ScheduleConfirmRequestActivity arg0) {
    }

    @Override
    public void injectScheduleSearchPickupPlaceActivity(ScheduleSearchPickupPlaceActivity arg0) {
    }

    @Override
    public void injectStartBidActivity(StartBidActivity arg0) {
    }

    @Override
    public void injectSupportRideIssuesActivity(SupportRideIssuesActivity arg0) {
    }

    @Override
    public void injectSupportChatActivity(SupportChatActivity arg0) {
    }

    @Override
    public void injectTicketActivity(TicketActivity arg0) {
    }

    @Override
    public void injectTicketDetailsActivity(TicketDetailsActivity arg0) {
    }

    @Override
    public void injectTicketListActivity(TicketListActivity arg0) {
    }

    @Override
    public void injectAccessContactActivity(AccessContactActivity arg0) {
    }

    @Override
    public void injectAddCardsActivity(AddCardsActivity arg0) {
    }

    @Override
    public void injectAddDifferenceWalletActivity(AddDifferenceWalletActivity arg0) {
    }

    @Override
    public void injectAddFundsActivity(AddFundsActivity arg0) {
    }

    @Override
    public void injectAddNotesActivity(AddNotesActivity arg0) {
    }

    @Override
    public void injectBankWithdrawalActivity(BankWithdrawalActivity arg0) {
    }

    @Override
    public void injectMoneyTransferSuccessActivity(MoneyTransferSuccessActivity arg0) {
    }

    @Override
    public void injectPayActivity(PayActivity arg0) {
    }

    @Override
    public void injectPayoutHistoryActivity(PayoutHistoryActivity arg0) {
    }

    @Override
    public void injectRechargeWalletActivity(RechargeWalletActivity arg0) {
    }

    @Override
    public void injectRequestPayoutActivity(RequestPayoutActivity arg0) {
    }

    @Override
    public void injectSendCreditActivity(SendCreditActivity arg0) {
    }

    @Override
    public void injectTransferHistoryActivity(TransferHistoryActivity arg0) {
    }

    @Override
    public void injectWalletBalanceActivity(WalletBalanceActivity arg0) {
    }

    @Override
    public void injectWalletTransactionActivity(WalletTransactionActivity arg0) {
    }

    @Override
    public void injectWebViewAddCardActivity(WebViewAddCardActivity arg0) {
    }

    @Override
    public void injectTermaConditionActivity(TermaConditionActivity arg0) {
    }

    @Override
    public void injectWebViewActivity(WebViewActivity arg0) {
    }

    @Override
    public void injectWebViewInvoiceActivity(WebViewInvoiceActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Set<String> getViewModelKeys() {
      return ImmutableSet.<String>of(AccountViewModel_HiltModules_KeyModule_ProvideFactory.provide(), AddPlaceViewModel_HiltModules_KeyModule_ProvideFactory.provide(), AddSavedPlaceViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ArrivingDriverViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ChangeLanguageViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ChangeLocationViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ChooseLoginViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ConfirmPickupViewModel_HiltModules_KeyModule_ProvideFactory.provide(), EditAccountViewModel_HiltModules_KeyModule_ProvideFactory.provide(), EditLocationSearchPickupViewModel_HiltModules_KeyModule_ProvideFactory.provide(), EnterPromocodeViewModel_HiltModules_KeyModule_ProvideFactory.provide(), HomeViewModel_HiltModules_KeyModule_ProvideFactory.provide(), LoginMobileViewModel_HiltModules_KeyModule_ProvideFactory.provide(), LookingForDriverViewModel_HiltModules_KeyModule_ProvideFactory.provide(), OTPConfirmViewModel_HiltModules_KeyModule_ProvideFactory.provide(), PlacePickerViewModel_HiltModules_KeyModule_ProvideFactory.provide(), RatingViewModel_HiltModules_KeyModule_ProvideFactory.provide(), RideHistoryViewModel_HiltModules_KeyModule_ProvideFactory.provide(), RideIssueSupportViewModel_HiltModules_KeyModule_ProvideFactory.provide(), SavedLocationViewModel_HiltModules_KeyModule_ProvideFactory.provide(), ScheduleViewModel_HiltModules_KeyModule_ProvideFactory.provide(), SignupEmailViewModel_HiltModules_KeyModule_ProvideFactory.provide(), SplashViewModel_HiltModules_KeyModule_ProvideFactory.provide(), StartBidViewModel_HiltModules_KeyModule_ProvideFactory.provide(), SupportChatViewModel_HiltModules_KeyModule_ProvideFactory.provide(), VerifyEmailViewModel_HiltModules_KeyModule_ProvideFactory.provide(), WalletViewModel_HiltModules_KeyModule_ProvideFactory.provide());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private SplashScreenActivity injectSplashScreenActivity2(SplashScreenActivity instance) {
      SplashScreenActivity_MembersInjector.injectHomeRepository(instance, singletonCImpl.provideHomeRepositoryProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private AddSavedPlaceActivity injectAddSavedPlaceActivity2(AddSavedPlaceActivity instance) {
      AddSavedPlaceActivity_MembersInjector.injectSearchRepository(instance, singletonCImpl.provideSavedPlaceSearchRepositoryProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends InRideApplication_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AccountViewModel> accountViewModelProvider;

    private Provider<AddPlaceViewModel> addPlaceViewModelProvider;

    private Provider<AddSavedPlaceViewModel> addSavedPlaceViewModelProvider;

    private Provider<ArrivingDriverViewModel> arrivingDriverViewModelProvider;

    private Provider<ChangeLanguageViewModel> changeLanguageViewModelProvider;

    private Provider<ChangeLocationViewModel> changeLocationViewModelProvider;

    private Provider<ChooseLoginViewModel> chooseLoginViewModelProvider;

    private Provider<ConfirmPickupViewModel> confirmPickupViewModelProvider;

    private Provider<EditAccountViewModel> editAccountViewModelProvider;

    private Provider<EditLocationSearchPickupViewModel> editLocationSearchPickupViewModelProvider;

    private Provider<EnterPromocodeViewModel> enterPromocodeViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<LoginMobileViewModel> loginMobileViewModelProvider;

    private Provider<LookingForDriverViewModel> lookingForDriverViewModelProvider;

    private Provider<OTPConfirmViewModel> oTPConfirmViewModelProvider;

    private Provider<PlacePickerViewModel> placePickerViewModelProvider;

    private Provider<RatingViewModel> ratingViewModelProvider;

    private Provider<RideHistoryViewModel> rideHistoryViewModelProvider;

    private Provider<RideIssueSupportViewModel> rideIssueSupportViewModelProvider;

    private Provider<SavedLocationViewModel> savedLocationViewModelProvider;

    private Provider<ScheduleViewModel> scheduleViewModelProvider;

    private Provider<SignupEmailViewModel> signupEmailViewModelProvider;

    private Provider<SplashViewModel> splashViewModelProvider;

    private Provider<StartBidViewModel> startBidViewModelProvider;

    private Provider<SupportChatViewModel> supportChatViewModelProvider;

    private Provider<VerifyEmailViewModel> verifyEmailViewModelProvider;

    private Provider<WalletViewModel> walletViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.accountViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.addPlaceViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.addSavedPlaceViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.arrivingDriverViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.changeLanguageViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.changeLocationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.chooseLoginViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.confirmPickupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.editAccountViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.editLocationSearchPickupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.enterPromocodeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 11);
      this.loginMobileViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 12);
      this.lookingForDriverViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 13);
      this.oTPConfirmViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 14);
      this.placePickerViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 15);
      this.ratingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 16);
      this.rideHistoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 17);
      this.rideIssueSupportViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 18);
      this.savedLocationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 19);
      this.scheduleViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 20);
      this.signupEmailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 21);
      this.splashViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 22);
      this.startBidViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 23);
      this.supportChatViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 24);
      this.verifyEmailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 25);
      this.walletViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 26);
    }

    @Override
    public Map<String, Provider<ViewModel>> getHiltViewModelMap() {
      return ImmutableMap.<String, Provider<ViewModel>>builderWithExpectedSize(27).put("com.inride.client.presentation.auth.account.AccountViewModel", ((Provider) accountViewModelProvider)).put("com.inride.client.presentation.addplace.AddPlaceViewModel", ((Provider) addPlaceViewModelProvider)).put("com.inride.client.presentation.savedplace.AddSavedPlaceViewModel", ((Provider) addSavedPlaceViewModelProvider)).put("com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel", ((Provider) arrivingDriverViewModelProvider)).put("com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageViewModel", ((Provider) changeLanguageViewModelProvider)).put("com.inride.client.presentation.changelocation.ChangeLocationViewModel", ((Provider) changeLocationViewModelProvider)).put("com.inride.client.presentation.auth.login.ChooseLoginViewModel", ((Provider) chooseLoginViewModelProvider)).put("com.inride.client.presentation.placepicker.ConfirmPickupViewModel", ((Provider) confirmPickupViewModelProvider)).put("com.inride.client.presentation.auth.account.editaccount.EditAccountViewModel", ((Provider) editAccountViewModelProvider)).put("com.inride.client.presentation.changelocation.EditLocationSearchPickupViewModel", ((Provider) editLocationSearchPickupViewModelProvider)).put("com.inride.client.presentation.promocode.EnterPromocodeViewModel", ((Provider) enterPromocodeViewModelProvider)).put("com.inride.client.presentation.home.HomeViewModel", ((Provider) homeViewModelProvider)).put("com.inride.client.presentation.auth.login.LoginMobileViewModel", ((Provider) loginMobileViewModelProvider)).put("com.inride.client.presentation.lookingfordriver.LookingForDriverViewModel", ((Provider) lookingForDriverViewModelProvider)).put("com.inride.client.presentation.auth.otp.OTPConfirmViewModel", ((Provider) oTPConfirmViewModelProvider)).put("com.inride.client.presentation.placepicker.PlacePickerViewModel", ((Provider) placePickerViewModelProvider)).put("com.inride.client.presentation.rating.RatingViewModel", ((Provider) ratingViewModelProvider)).put("com.inride.client.presentation.ridehistory.RideHistoryViewModel", ((Provider) rideHistoryViewModelProvider)).put("com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel", ((Provider) rideIssueSupportViewModelProvider)).put("com.inride.client.presentation.savedlocation.SavedLocationViewModel", ((Provider) savedLocationViewModelProvider)).put("com.inride.client.presentation.schedule.ScheduleViewModel", ((Provider) scheduleViewModelProvider)).put("com.inride.client.presentation.auth.signup.SignupEmailViewModel", ((Provider) signupEmailViewModelProvider)).put("com.inride.client.presentation.auth.splash.SplashViewModel", ((Provider) splashViewModelProvider)).put("com.inride.client.presentation.startbid.StartBidViewModel", ((Provider) startBidViewModelProvider)).put("com.inride.client.presentation.supportchat.SupportChatViewModel", ((Provider) supportChatViewModelProvider)).put("com.inride.client.presentation.auth.verifyemail.VerifyEmailViewModel", ((Provider) verifyEmailViewModelProvider)).put("com.inride.client.presentation.wallet.viewmodel.WalletViewModel", ((Provider) walletViewModelProvider)).build();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.inride.client.presentation.auth.account.AccountViewModel 
          return (T) new AccountViewModel(singletonCImpl.provideAccountRepositoryProvider.get());

          case 1: // com.inride.client.presentation.addplace.AddPlaceViewModel 
          return (T) new AddPlaceViewModel(singletonCImpl.provideAddPlaceRepositoryProvider.get());

          case 2: // com.inride.client.presentation.savedplace.AddSavedPlaceViewModel 
          return (T) new AddSavedPlaceViewModel(singletonCImpl.provideSavedPlaceSearchRepositoryProvider.get(), singletonCImpl.provideAddPlaceRepositoryProvider.get());

          case 3: // com.inride.client.presentation.arriving.viewmodel.ArrivingDriverViewModel 
          return (T) new ArrivingDriverViewModel(singletonCImpl.provideArrivingDriverRepositoryProvider.get());

          case 4: // com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageViewModel 
          return (T) new ChangeLanguageViewModel(singletonCImpl.provideChangeLanguageRepositoryProvider.get());

          case 5: // com.inride.client.presentation.changelocation.ChangeLocationViewModel 
          return (T) new ChangeLocationViewModel(singletonCImpl.provideChangeLocationRepositoryProvider.get());

          case 6: // com.inride.client.presentation.auth.login.ChooseLoginViewModel 
          return (T) new ChooseLoginViewModel(singletonCImpl.provideChooseLoginRepositoryProvider.get());

          case 7: // com.inride.client.presentation.placepicker.ConfirmPickupViewModel 
          return (T) new ConfirmPickupViewModel(singletonCImpl.providePlacePickerRepositoryProvider.get());

          case 8: // com.inride.client.presentation.auth.account.editaccount.EditAccountViewModel 
          return (T) new EditAccountViewModel(singletonCImpl.provideEditAccountRepositoryProvider.get());

          case 9: // com.inride.client.presentation.changelocation.EditLocationSearchPickupViewModel 
          return (T) new EditLocationSearchPickupViewModel(singletonCImpl.provideChangeLocationRepositoryProvider.get());

          case 10: // com.inride.client.presentation.promocode.EnterPromocodeViewModel 
          return (T) new EnterPromocodeViewModel(singletonCImpl.provideEnterPromocodeRepositoryProvider.get());

          case 11: // com.inride.client.presentation.home.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.provideHomeRepositoryProvider.get());

          case 12: // com.inride.client.presentation.auth.login.LoginMobileViewModel 
          return (T) new LoginMobileViewModel(singletonCImpl.provideLoginMobileRepositoryProvider.get());

          case 13: // com.inride.client.presentation.lookingfordriver.LookingForDriverViewModel 
          return (T) new LookingForDriverViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 14: // com.inride.client.presentation.auth.otp.OTPConfirmViewModel 
          return (T) new OTPConfirmViewModel(singletonCImpl.provideOTPConfirmRepositoryProvider.get());

          case 15: // com.inride.client.presentation.placepicker.PlacePickerViewModel 
          return (T) new PlacePickerViewModel(singletonCImpl.providePlacePickerRepositoryProvider.get());

          case 16: // com.inride.client.presentation.rating.RatingViewModel 
          return (T) new RatingViewModel(singletonCImpl.provideRatingRepositoryProvider.get());

          case 17: // com.inride.client.presentation.ridehistory.RideHistoryViewModel 
          return (T) new RideHistoryViewModel(singletonCImpl.provideRideHistoryRepositoryProvider.get());

          case 18: // com.inride.client.presentation.rideissuesupport.RideIssueSupportViewModel 
          return (T) new RideIssueSupportViewModel(singletonCImpl.provideRideIssueSupportRepositoryProvider.get());

          case 19: // com.inride.client.presentation.savedlocation.SavedLocationViewModel 
          return (T) new SavedLocationViewModel(singletonCImpl.provideSavedLocationRepositoryProvider.get());

          case 20: // com.inride.client.presentation.schedule.ScheduleViewModel 
          return (T) new ScheduleViewModel(singletonCImpl.provideScheduleRepositoryProvider.get());

          case 21: // com.inride.client.presentation.auth.signup.SignupEmailViewModel 
          return (T) new SignupEmailViewModel(singletonCImpl.provideSignupRepositoryProvider.get());

          case 22: // com.inride.client.presentation.auth.splash.SplashViewModel 
          return (T) new SplashViewModel(singletonCImpl.provideSplashRepositoryProvider.get());

          case 23: // com.inride.client.presentation.startbid.StartBidViewModel 
          return (T) new StartBidViewModel(singletonCImpl.provideStartBidRepositoryProvider.get());

          case 24: // com.inride.client.presentation.supportchat.SupportChatViewModel 
          return (T) new SupportChatViewModel(singletonCImpl.provideSupportChatRepositoryProvider.get());

          case 25: // com.inride.client.presentation.auth.verifyemail.VerifyEmailViewModel 
          return (T) new VerifyEmailViewModel(singletonCImpl.provideVerifyEmailRepositoryProvider.get());

          case 26: // com.inride.client.presentation.wallet.viewmodel.WalletViewModel 
          return (T) new WalletViewModel(singletonCImpl.provideWalletRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends InRideApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;

      initialize();

    }

    @SuppressWarnings("unchecked")
    private void initialize() {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends InRideApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends InRideApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<OkHttpClient> provideOkHttpClientProvider;

    private Provider<Retrofit> provideOpenStreetRetrofitProvider;

    private Provider<OpenStreetApiService> provideOpenStreetApiServiceProvider;

    private Provider<Retrofit> provideGoogleMapsRetrofitProvider;

    private Provider<GoogleMapsApiService> provideGoogleMapsApiServiceProvider;

    private Provider<Retrofit> providePolylineRetrofitProvider;

    private Provider<PolylineApiService> providePolylineApiServiceProvider;

    private Provider<HomeRepository> provideHomeRepositoryProvider;

    private Provider<SavedPlaceSearchRepository> provideSavedPlaceSearchRepositoryProvider;

    private Provider<AccountRepository> provideAccountRepositoryProvider;

    private Provider<AddPlaceRepository> provideAddPlaceRepositoryProvider;

    private Provider<ArrivingDriverRepository> provideArrivingDriverRepositoryProvider;

    private Provider<ChangeLanguageRepository> provideChangeLanguageRepositoryProvider;

    private Provider<ChangeLocationRepository> provideChangeLocationRepositoryProvider;

    private Provider<ChooseLoginRepository> provideChooseLoginRepositoryProvider;

    private Provider<PlacePickerRepository> providePlacePickerRepositoryProvider;

    private Provider<EditAccountRepository> provideEditAccountRepositoryProvider;

    private Provider<EnterPromocodeRepository> provideEnterPromocodeRepositoryProvider;

    private Provider<LoginMobileRepository> provideLoginMobileRepositoryProvider;

    private Provider<OTPConfirmRepository> provideOTPConfirmRepositoryProvider;

    private Provider<RatingRepository> provideRatingRepositoryProvider;

    private Provider<RideHistoryRepository> provideRideHistoryRepositoryProvider;

    private Provider<RideIssueSupportRepository> provideRideIssueSupportRepositoryProvider;

    private Provider<SavedLocationRepository> provideSavedLocationRepositoryProvider;

    private Provider<ScheduleRepository> provideScheduleRepositoryProvider;

    private Provider<SignupRepository> provideSignupRepositoryProvider;

    private Provider<SplashRepositoryNew> provideSplashRepositoryProvider;

    private Provider<StartBidRepository> provideStartBidRepositoryProvider;

    private Provider<SupportChatRepository> provideSupportChatRepositoryProvider;

    private Provider<VerifyEmailRepository> provideVerifyEmailRepositoryProvider;

    private Provider<WalletRepository> provideWalletRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private ApiInterface apiInterface() {
      return NetworkModule_ProvideApiServiceNewFactory.provideApiServiceNew(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), provideOkHttpClientProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 1));
      this.provideOpenStreetRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 3));
      this.provideOpenStreetApiServiceProvider = DoubleCheck.provider(new SwitchingProvider<OpenStreetApiService>(singletonCImpl, 2));
      this.provideGoogleMapsRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 5));
      this.provideGoogleMapsApiServiceProvider = DoubleCheck.provider(new SwitchingProvider<GoogleMapsApiService>(singletonCImpl, 4));
      this.providePolylineRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 7));
      this.providePolylineApiServiceProvider = DoubleCheck.provider(new SwitchingProvider<PolylineApiService>(singletonCImpl, 6));
      this.provideHomeRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<HomeRepository>(singletonCImpl, 0));
      this.provideSavedPlaceSearchRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SavedPlaceSearchRepository>(singletonCImpl, 8));
      this.provideAccountRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AccountRepository>(singletonCImpl, 9));
      this.provideAddPlaceRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AddPlaceRepository>(singletonCImpl, 10));
      this.provideArrivingDriverRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ArrivingDriverRepository>(singletonCImpl, 11));
      this.provideChangeLanguageRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ChangeLanguageRepository>(singletonCImpl, 12));
      this.provideChangeLocationRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ChangeLocationRepository>(singletonCImpl, 13));
      this.provideChooseLoginRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ChooseLoginRepository>(singletonCImpl, 14));
      this.providePlacePickerRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<PlacePickerRepository>(singletonCImpl, 15));
      this.provideEditAccountRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<EditAccountRepository>(singletonCImpl, 16));
      this.provideEnterPromocodeRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<EnterPromocodeRepository>(singletonCImpl, 17));
      this.provideLoginMobileRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<LoginMobileRepository>(singletonCImpl, 18));
      this.provideOTPConfirmRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<OTPConfirmRepository>(singletonCImpl, 19));
      this.provideRatingRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RatingRepository>(singletonCImpl, 20));
      this.provideRideHistoryRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RideHistoryRepository>(singletonCImpl, 21));
      this.provideRideIssueSupportRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RideIssueSupportRepository>(singletonCImpl, 22));
      this.provideSavedLocationRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SavedLocationRepository>(singletonCImpl, 23));
      this.provideScheduleRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ScheduleRepository>(singletonCImpl, 24));
      this.provideSignupRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SignupRepository>(singletonCImpl, 25));
      this.provideSplashRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SplashRepositoryNew>(singletonCImpl, 26));
      this.provideStartBidRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<StartBidRepository>(singletonCImpl, 27));
      this.provideSupportChatRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SupportChatRepository>(singletonCImpl, 28));
      this.provideVerifyEmailRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<VerifyEmailRepository>(singletonCImpl, 29));
      this.provideWalletRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<WalletRepository>(singletonCImpl, 30));
    }

    @Override
    public void injectInRideApplication(InRideApplication inRideApplication) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.inride.client.data.repository.HomeRepository 
          return (T) RepositoryModule_ProvideHomeRepositoryFactory.provideHomeRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.apiInterface(), singletonCImpl.provideOpenStreetApiServiceProvider.get(), singletonCImpl.provideGoogleMapsApiServiceProvider.get(), singletonCImpl.providePolylineApiServiceProvider.get());

          case 1: // okhttp3.OkHttpClient 
          return (T) NetworkModule_ProvideOkHttpClientFactory.provideOkHttpClient(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.inride.client.data.remote.OpenStreetApiService 
          return (T) NetworkModule_ProvideOpenStreetApiServiceFactory.provideOpenStreetApiService(singletonCImpl.provideOpenStreetRetrofitProvider.get());

          case 3: // @com.inride.client.core.di.OpenStreetRetrofit retrofit2.Retrofit 
          return (T) NetworkModule_ProvideOpenStreetRetrofitFactory.provideOpenStreetRetrofit();

          case 4: // com.inride.client.data.remote.GoogleMapsApiService 
          return (T) NetworkModule_ProvideGoogleMapsApiServiceFactory.provideGoogleMapsApiService(singletonCImpl.provideGoogleMapsRetrofitProvider.get());

          case 5: // @com.inride.client.core.di.GoogleMapsRetrofit retrofit2.Retrofit 
          return (T) NetworkModule_ProvideGoogleMapsRetrofitFactory.provideGoogleMapsRetrofit();

          case 6: // com.inride.client.data.remote.PolylineApiService 
          return (T) NetworkModule_ProvidePolylineApiServiceFactory.providePolylineApiService(singletonCImpl.providePolylineRetrofitProvider.get());

          case 7: // @com.inride.client.core.di.PolylineRetrofit retrofit2.Retrofit 
          return (T) NetworkModule_ProvidePolylineRetrofitFactory.providePolylineRetrofit();

          case 8: // com.inride.client.data.repository.SavedPlaceSearchRepository 
          return (T) RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory.provideSavedPlaceSearchRepository(singletonCImpl.apiInterface(), singletonCImpl.provideGoogleMapsApiServiceProvider.get());

          case 9: // com.inride.client.data.repository.AccountRepository 
          return (T) RepositoryModule_ProvideAccountRepositoryFactory.provideAccountRepository(singletonCImpl.apiInterface());

          case 10: // com.inride.client.data.repository.AddPlaceRepository 
          return (T) RepositoryModule_ProvideAddPlaceRepositoryFactory.provideAddPlaceRepository(singletonCImpl.apiInterface());

          case 11: // com.inride.client.presentation.arriving.repository.ArrivingDriverRepository 
          return (T) ArrivingModule_ProvideArrivingDriverRepositoryFactory.provideArrivingDriverRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 12: // com.inride.client.data.repository.ChangeLanguageRepository 
          return (T) RepositoryModule_ProvideChangeLanguageRepositoryFactory.provideChangeLanguageRepository(singletonCImpl.apiInterface());

          case 13: // com.inride.client.data.repository.ChangeLocationRepository 
          return (T) RepositoryModule_ProvideChangeLocationRepositoryFactory.provideChangeLocationRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.apiInterface(), singletonCImpl.provideGoogleMapsApiServiceProvider.get(), singletonCImpl.provideOpenStreetApiServiceProvider.get());

          case 14: // com.inride.client.data.repository.ChooseLoginRepository 
          return (T) RepositoryModule_ProvideChooseLoginRepositoryFactory.provideChooseLoginRepository(singletonCImpl.apiInterface());

          case 15: // com.inride.client.data.repository.PlacePickerRepository 
          return (T) RepositoryModule_ProvidePlacePickerRepositoryFactory.providePlacePickerRepository(singletonCImpl.apiInterface(), singletonCImpl.provideOpenStreetApiServiceProvider.get());

          case 16: // com.inride.client.data.repository.EditAccountRepository 
          return (T) RepositoryModule_ProvideEditAccountRepositoryFactory.provideEditAccountRepository(singletonCImpl.apiInterface());

          case 17: // com.inride.client.data.repository.EnterPromocodeRepository 
          return (T) RepositoryModule_ProvideEnterPromocodeRepositoryFactory.provideEnterPromocodeRepository(singletonCImpl.apiInterface());

          case 18: // com.inride.client.data.repository.LoginMobileRepository 
          return (T) RepositoryModule_ProvideLoginMobileRepositoryFactory.provideLoginMobileRepository(singletonCImpl.apiInterface());

          case 19: // com.inride.client.data.repository.OTPConfirmRepository 
          return (T) RepositoryModule_ProvideOTPConfirmRepositoryFactory.provideOTPConfirmRepository(singletonCImpl.apiInterface());

          case 20: // com.inride.client.data.repository.RatingRepository 
          return (T) RepositoryModule_ProvideRatingRepositoryFactory.provideRatingRepository(singletonCImpl.apiInterface(), ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 21: // com.inride.client.data.repository.RideHistoryRepository 
          return (T) RepositoryModule_ProvideRideHistoryRepositoryFactory.provideRideHistoryRepository(singletonCImpl.apiInterface());

          case 22: // com.inride.client.data.repository.RideIssueSupportRepository 
          return (T) RepositoryModule_ProvideRideIssueSupportRepositoryFactory.provideRideIssueSupportRepository(singletonCImpl.apiInterface());

          case 23: // com.inride.client.data.repository.SavedLocationRepository 
          return (T) RepositoryModule_ProvideSavedLocationRepositoryFactory.provideSavedLocationRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.apiInterface());

          case 24: // com.inride.client.data.repository.ScheduleRepository 
          return (T) RepositoryModule_ProvideScheduleRepositoryFactory.provideScheduleRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.apiInterface(), singletonCImpl.provideOpenStreetApiServiceProvider.get(), singletonCImpl.provideGoogleMapsApiServiceProvider.get(), singletonCImpl.providePolylineApiServiceProvider.get());

          case 25: // com.inride.client.data.repository.SignupRepository 
          return (T) RepositoryModule_ProvideSignupRepositoryFactory.provideSignupRepository(singletonCImpl.apiInterface());

          case 26: // com.inride.client.data.repository.SplashRepositoryNew 
          return (T) RepositoryModule_ProvideSplashRepositoryFactory.provideSplashRepository(singletonCImpl.apiInterface());

          case 27: // com.inride.client.data.repository.StartBidRepository 
          return (T) RepositoryModule_ProvideStartBidRepositoryFactory.provideStartBidRepository(singletonCImpl.apiInterface(), singletonCImpl.provideOpenStreetApiServiceProvider.get(), singletonCImpl.providePolylineApiServiceProvider.get());

          case 28: // com.inride.client.data.repository.SupportChatRepository 
          return (T) RepositoryModule_ProvideSupportChatRepositoryFactory.provideSupportChatRepository(singletonCImpl.apiInterface());

          case 29: // com.inride.client.data.repository.VerifyEmailRepository 
          return (T) RepositoryModule_ProvideVerifyEmailRepositoryFactory.provideVerifyEmailRepository(singletonCImpl.apiInterface());

          case 30: // com.inride.client.data.repository.WalletRepository 
          return (T) RepositoryModule_ProvideWalletRepositoryFactory.provideWalletRepository(singletonCImpl.apiInterface());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
