package com.talha.icallmanagerpro;
import android.telecom.Call;
import android.telecom.InCallService;
/** Android's system-bound in-call service. Audio recording is deliberately not implemented. */
public class PhoneService extends InCallService {
    @Override public void onCallAdded(Call call) {
        super.onCallAdded(call);
        // System call UI / call controls are managed by Android and the selected default dialer.
    }
}
