package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.UserData;

/**
 * Parses an XML element into a UserData object containing account and profile information.
 *
 * Author: Feiran Wu u7896083
 */
public class UserDataParser implements DataParser<UserData> {

    /**
     * Parses the given XML element into a UserData instance.
     *
     * @param e the XML element containing user data
     * @return UserData object with parsed fields
     */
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