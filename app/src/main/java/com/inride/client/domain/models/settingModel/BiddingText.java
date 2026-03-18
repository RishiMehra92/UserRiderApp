package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class BiddingText {

@SerializedName("recommended_fare")
@Expose
private RecommendedFare recommendedFare;
@SerializedName("min_fare_error")
@Expose
private MinFareError minFareError;
@SerializedName("max_fare_error")
@Expose
private MaxFareError maxFareError;

public RecommendedFare getRecommendedFare() {
return recommendedFare;
}

public void setRecommendedFare(RecommendedFare recommendedFare) {
this.recommendedFare = recommendedFare;
}

public MinFareError getMinFareError() {
return minFareError;
}

public void setMinFareError(MinFareError minFareError) {
this.minFareError = minFareError;
}

public MaxFareError getMaxFareError() {
return maxFareError;
}

public void setMaxFareError(MaxFareError maxFareError) {
this.maxFareError = maxFareError;
}

}