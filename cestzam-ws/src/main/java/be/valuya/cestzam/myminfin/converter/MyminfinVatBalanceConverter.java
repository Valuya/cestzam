package be.valuya.cestzam.myminfin.converter;

import be.valuya.cestzam.api.model.myminfin.vatbalance.MyminfinCurrentVatBalance;
import be.valuya.cestzam.core.service.myminfin.rest.vatbalance.CurrentVatBalance;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MyminfinVatBalanceConverter {

    public MyminfinCurrentVatBalance toMyminfinCurrentVatBalance(CurrentVatBalance vatBalance) {
        MyminfinCurrentVatBalance myminfinCurrentVatBalance = new MyminfinCurrentVatBalance();

        myminfinCurrentVatBalance.setCompanyNumber(vatBalance.getCompanyNumber());
        myminfinCurrentVatBalance.setCurrentPeriod(vatBalance.getCurrentPeriod());
        myminfinCurrentVatBalance.setCurrentDate(vatBalance.getCurrentDate());
        myminfinCurrentVatBalance.setCurrentDueAmount(vatBalance.getCurrentDueAmount());
        return myminfinCurrentVatBalance;
    }
}
