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
package net.siisise.iso.asn1.tag;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.siisise.bind.Rebind;
import net.siisise.bind.format.TypeFallFormat;
import net.siisise.io.BASE64;
import net.siisise.io.BitPacket;
import net.siisise.iso.asn1.ASN1;
import net.siisise.iso.asn1.ASN1Tag;
import net.siisise.xml.XDocument;
import net.siisise.xml.XElement;

/**
 *
 */
public class ASN1XXMLFormat extends TypeFallFormat<XElement> {

    private final XDocument doc;

    public ASN1XXMLFormat(XDocument doc) {
        this.doc = doc;
    }
    @Override
    public XElement nullFormat() {
        return doc.createElement(ASN1.NULL.name());
    }

    @Override
    public XElement booleanFormat(boolean bool) {
        XElement tag = doc.createElement(ASN1.BOOLEAN.name());
        tag.setTextContent(Boolean.toString(bool));
        return tag;
    }

    @Override
    public XElement numberFormat(Number num) {
        XElement ele;
        if (num instanceof Double || num instanceof Float || num instanceof BigDecimal) {
            ele = doc.createElement(ASN1.REAL.name());
        } else {
            ele = doc.createElement(ASN1.INTEGER.name());
        }
        ele.setTextContent(num.toString());
        return ele;
    }

    /**
     * 
     * @param str 文字列
     * @return 
     */
    @Override
    public XElement stringFormat(String str) {
        XElement ele = doc.createElement("UTF8String");
        ele.setTextContent(str);
        return ele;
    }
    /**
     * 各種文字列型
     *
     * @param seq 文字列
     * @return それっぽい文字列
     */
    @Override
    public XElement stringFormat(CharSequence seq) {
        if (seq instanceof ASN1String) {
            return toElement((ASN1String) seq);
        } else {
            return stringFormat(seq.toString());
        }
    }

    @Override
    public XElement uriFormat(URI uri) {
        String scheme = uri.getScheme();
        if ("urn".equals(scheme)) {
            String u = uri.toString();
            if (u.startsWith("urn:oid:")) {
                return oidFormat(u.substring(8));
            }
        }
        return stringFormat(uri.toString());
    }

    private XElement oidFormat(String oid) {
        ASN1Tag tag = new OBJECTIDENTIFIER(oid);
        return toElement(tag);
    }

    private XElement toElement(ASN1Tag tag) {
        ASN1 asn = ASN1.valueOf(tag.getTag().intValue());
        String eleName = asn.name();
        XElement ele = doc.createElement(eleName);
        ele.setTextContent(tag.getValue().toString());
        return ele;
    }

    /**
     * SEQUENCE / SEQUENCE OF
     *
     * @param map
     * @return
     */
    @Override
    public XElement mapFormat(Map map) {
        XElement ele = doc.createElement("SEQUENCE");
        for (Map.Entry<?, ?> e : ((Map<?, ?>) map).entrySet()) {
            XElement ent = Rebind.valueOf(e.getValue(), this);
            ent.setAttribute("name", (String) e.getKey());
            ele.append(ent);
        }
        return ele;
    }

    /**
     * SET / SET OF
     *
     * @param set これくしょん
     * @return XML
     */
    @Override
    public XElement setFormat(Set set) {
        XElement ele = doc.createElement("SET");
        for (Object e : set) {
            XElement ent = Rebind.valueOf(e, this);
            ele.append(ent);
        }
        return ele;
    }

    /**
     * SEQUENCE / SEQUENCE OF / SET / SET OF.
     * なんとなく分ける
     *
     * @param col 一覧
     * @return XML
     */
    @Override
    public XElement collectionFormat(Collection col) {
        if (col instanceof List) {
            return listFormat((List) col);
        } else if (col instanceof Set) {
            return setFormat((Set) col);
        } else { // LinkedHashMapのvalues などはCollection
            return listFormat(new ArrayList(col));
        }
    }

    /**
     * OCTETSTRING
     *
     * @param data
     * @return
     */
    @Override
    public XElement byteArrayFormat(byte[] data) {
        XElement ele = doc.createElement(ASN1.OCTETSTRING.name());
        // ele.setAttribute("ex", new String(data, StandardCharsets.UTF_8));
        BASE64 b64 = new BASE64();
        String val = b64.encode(data);
        ele.setTextContent(val);
        return ele;
    }

    /**
     * BITSTRING
     *
     * @param bits
     * @return
     */
    @Override
    public XElement bitArrayFormat(BitPacket bits) {
        XElement ele = doc.createElement(ASN1.BITSTRING.name());
        long bitlen = bits.bitLength();
        int byteLen = (int) (bitlen / 8); // フルで埋まるバイト
        byte[] data = new byte[(int) (bitlen + 7 / 8)];
        bits.read(data, 0, byteLen);

        bits.readBit(data, 0, bitlen);
        int b = (int) bitlen % 8;
        if (b != 0) {

        }
        ele.setAttribute("bitlen", String.valueOf(bitlen));
        BASE64 b64 = new BASE64();
        String val = b64.encode(data);
        ele.setTextContent(val);
        return ele;

    }
}
