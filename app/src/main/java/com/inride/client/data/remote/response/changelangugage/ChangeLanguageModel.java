package com.inride.client.data.remote.response.changelangugage;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ChangeLanguageModel {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("locales")
@Expose
private List<String> locales;
@SerializedName("locale_set")
@Expose
private List<LocaleSet> localeSet;
@SerializedName("locale_preference_enabled")
@Expose
private String localePreferenceEnabled;
@SerializedName("registration_enabled")
@Expose
private String registrationEnabled;
@SerializedName("default_country_code")
@Expose
private String defaultCountryCode;
@SerializedName("default_sub_country_code")
@Expose
private String defaultSubCountryCode;
@SerializedName("default_country_iso")
@Expose
private String defaultCountryIso;
@SerializedName("show_terms")
@Expose
private Integer showTerms;
@SerializedName("driver_otp_via_call_enabled")
@Expose
private String driverOtpViaCallEnabled;
@SerializedName("driver_email_optional")
@Expose
private Integer driverEmailOptional;
@SerializedName("default_lang")
@Expose
private String defaultLang;

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public List<String> getLocales() {
return locales;
}

public void setLocales(List<String> locales) {
this.locales = locales;
}

public List<LocaleSet> getLocaleSet() {
return localeSet;
}

public void setLocaleSet(List<LocaleSet> localeSet) {
this.localeSet = localeSet;
}

public String getLocalePreferenceEnabled() {
return localePreferenceEnabled;
}

public void setLocalePreferenceEnabled(String localePreferenceEnabled) {
this.localePreferenceEnabled = localePreferenceEnabled;
}

public String getRegistrationEnabled() {
return registrationEnabled;
}

public void setRegistrationEnabled(String registrationEnabled) {
this.registrationEnabled = registrationEnabled;
}

public String getDefaultCountryCode() {
return defaultCountryCode;
}

public void setDefaultCountryCode(String defaultCountryCode) {
this.defaultCountryCode = defaultCountryCode;
}

public String getDefaultSubCountryCode() {
return defaultSubCountryCode;
}

public void setDefaultSubCountryCode(String defaultSubCountryCode) {
this.defaultSubCountryCode = defaultSubCountryCode;
}

public String getDefaultCountryIso() {
return defaultCountryIso;
}

public void setDefaultCountryIso(String defaultCountryIso) {
this.defaultCountryIso = defaultCountryIso;
}

public Integer getShowTerms() {
return showTerms;
}

public void setShowTerms(Integer showTerms) {
this.showTerms = showTerms;
}

public String getDriverOtpViaCallEnabled() {
return driverOtpViaCallEnabled;
}

public void setDriverOtpViaCallEnabled(String driverOtpViaCallEnabled) {
this.driverOtpViaCallEnabled = driverOtpViaCallEnabled;
}

public Integer getDriverEmailOptional() {
return driverEmailOptional;
}

public void setDriverEmailOptional(Integer driverEmailOptional) {
this.driverEmailOptional = driverEmailOptional;
}

public String getDefaultLang() {
return defaultLang;
}

public void setDefaultLang(String defaultLang) {
this.defaultLang = defaultLang;
}

}