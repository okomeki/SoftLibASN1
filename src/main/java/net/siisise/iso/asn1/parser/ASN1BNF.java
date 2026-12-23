/*
 * Copyright 2026 okome.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.siisise.iso.asn1.parser;

import net.siisise.abnf.ABNF;
import net.siisise.abnf.ABNFReg;
import net.siisise.abnf.parser5234.ABNF5234;

/**
 * X.680 の ABNF.
 * 書いてみる
 */
public class ASN1BNF {

    public static final ABNFReg REG = new ABNFReg();
    // 41.2
    public static final ABNF NumericString = REG.rule("numericstring", ABNF5234.DIGIT.or1(ABNF5234.SP).x());
    public static final ABNF PrintableString = REG.rule("printablestring", ABNF5234.ALPHA.or1(ABNF5234.DIGIT, ABNF5234.SP, ABNF.list("'()+,-./:=?")).x());
    public static final ABNF BMPString = REG.rule("bmpstring", ABNF.range(0, 0xd7ff).or1(0xe000,0xffff).x());
}
