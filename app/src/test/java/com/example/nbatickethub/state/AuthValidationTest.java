package com.example.nbatickethub.state;

import org.junit.Test;
import static org.junit.Assert.*;

public class AuthValidationTest {
    @Test public void namesAndEmailRequireMeaningfulValues() {
        assertFalse(AuthValidation.validName("  "));assertTrue(AuthValidation.validName("Nguyễn An"));
        assertFalse(AuthValidation.validName(new String(new char[51]).replace('\0','a')));
        assertFalse(AuthValidation.validEmail("not-an-email"));assertFalse(AuthValidation.validEmail("a b@example.com"));
        assertFalse(AuthValidation.validEmail("a@@example.com"));assertTrue(AuthValidation.validEmail(" fan+nba@example.com "));
    }
    @Test public void loginAcceptsExistingPasswordsAndSignupAppliesMinimumWithoutTrimming() {
        assertFalse(AuthValidation.validPassword("",false));assertFalse(AuthValidation.validPassword(null,true));
        assertTrue(AuthValidation.validPassword("x",false));assertFalse(AuthValidation.validPassword("12345",true));
        assertTrue(AuthValidation.validPassword(" 1234 ",true));
    }
}
