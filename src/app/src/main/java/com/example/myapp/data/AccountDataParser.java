package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.AccountData;

/**
 * Parser implementation to convert an XML element into an AccountData instance.
 */
public class AccountDataParser implements DataParser<AccountData> {
    @Override
    public AccountData parse(Element e) {
        int accountID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String name = e.getElementsByTagName("name").item(0).getTextContent();
        String email = e.getElementsByTagName("email").item(0).getTextContent();
        String password = e.getElementsByTagName("password").item(0).getTextContent();

        return new AccountData(accountID, name, email, password);
    }
}