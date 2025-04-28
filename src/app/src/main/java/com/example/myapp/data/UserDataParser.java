package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.UserData;

/**
 * Parser implementation to convert an XML element into a UserData instance.
 */
public class UserDataParser implements DataParser<UserData> {
    @Override
    public UserData parse(Element e) {
        int accountID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String name = e.getElementsByTagName("username").item(0).getTextContent();
        String email = e.getElementsByTagName("email").item(0).getTextContent();
        String password = e.getElementsByTagName("password").item(0).getTextContent();
        long phoneNum = Long.parseLong(e.getElementsByTagName("phoneNum").item(0).getTextContent());
        String introduction = e.getElementsByTagName("introduction").item(0).getTextContent();
        boolean profileIsPrivate = Boolean.parseBoolean(e.getElementsByTagName("profileIsPrivate").item(0).getTextContent());

        return new UserData(accountID, name, email, password, phoneNum, introduction, profileIsPrivate);
    }
}