package com.pccwglobal.epicor.proxy.vo.common;

import java.io.InputStream;

public class Attachment {

  private String fileName;
  private InputStream input;
  private byte[] bytes;

  public String getFileName() {
    return fileName;
  }

  public InputStream getInput() {
    return input;
  }

  public byte[] getBytes() {
    return bytes;
  }

  public Attachment(String fileName, InputStream input) {
    this.fileName = fileName;
    this.input = input;
  }

  public Attachment(String fileName, byte[] bytes) {
    this.fileName = fileName;
    this.bytes = bytes;
  }
}
