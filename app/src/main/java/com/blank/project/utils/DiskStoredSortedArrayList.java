package com.blank.project.utils;


import androidx.annotation.NonNull;

import com.blank.project.Constants;
import com.blank.project.models.MapEntrySorted;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.util.ArrayList;

public class DiskStoredSortedArrayList<T> extends ArrayList<T> {

    private final int bufferSize;
    private String cacheIndexFilePath;
    private RandomAccessFile cacheFile;
    private final MapEntries mapEntries = new MapEntries();
    private final EntryCaches entryCaches = new EntryCaches();

    public DiskStoredSortedArrayList() {
        bufferSize = 30;
    }

    public DiskStoredSortedArrayList(int bufferSize, String cacheFolderPath, String cacheFilePath, String cacheIndexFilePath) {
        this.bufferSize = bufferSize;
        this.cacheIndexFilePath = cacheIndexFilePath;
        final File cacheFolderFile = new File(cacheFolderPath);
        if (!cacheFolderFile.exists()) cacheFolderFile.mkdirs();
        try {
            cacheFile = new RandomAccessFile(cacheFilePath, "rw");
            try (final RandomAccessFile cacheIndexFile = new RandomAccessFile(cacheIndexFilePath, "rw")) {
                if (cacheIndexFile.length() > 0) {
                    final byte[] buf = new byte[(int) cacheIndexFile.length()];
                    cacheIndexFile.read(buf);
//                final Object object = ObjectHelper.convertFromBytes(buf, null);
//                if (object != null) {
//                    if (!(object instanceof MapEntries) && object instanceof ArrayList) {
//                        if (((ArrayList<?>) object).get(0) instanceof MapEntry) {
//                            final ArrayList<MapEntry> oldMapEntryes = (ArrayList<MapEntry>) object;
//                            for (int i = 0; i < oldMapEntryes.size(); i++) {
//                                final MapEntry mapEntry = oldMapEntryes.get(i);
//                                final MapEntrySorted mapEntrySorted = new MapEntrySorted(mapEntry.getStartByte(), mapEntry.getLength());
//                                mapEntrySorted.setId(i);
//                                mapEntries.add(mapEntrySorted);
//                            }
//                            saveIndex();
//                        }
//                    } else
//                        mapEntries.addAll((MapEntries) object);
//                }
                    final MapEntries mapEntryArrayList = (MapEntries) ObjectHelper.convertFromBytes(buf, null);
                    if (mapEntryArrayList != null)
                        mapEntries.addAll(mapEntryArrayList);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void loadList(String cacheFolderPath, String cacheFilePath, String cacheIndexFilePath) {
        if (cacheFilePath != null && cacheFile != null) {
            saveIndex();
            freeResourcesClose();
        }
        this.cacheIndexFilePath = cacheIndexFilePath;
        final File cacheFolderFile = new File(cacheFolderPath);
        if (!cacheFolderFile.exists()) cacheFolderFile.mkdirs();
        try {
            cacheFile = new RandomAccessFile(cacheFilePath, "rw");
            try (final RandomAccessFile cacheIndexFile = new RandomAccessFile(cacheIndexFilePath, "rw")) {
                if (cacheIndexFile.length() > 0) {
                    final byte[] buf = new byte[(int) cacheIndexFile.length()];
                    cacheIndexFile.read(buf);
//                final Object object = ObjectHelper.convertFromBytes(buf, null);
//                if (object != null) {
//                    if (!(object instanceof MapEntries) && object instanceof ArrayList) {
//                        if (((ArrayList<?>) object).get(0) instanceof MapEntry) {
//                            final ArrayList<MapEntry> oldMapEntryes = (ArrayList<MapEntry>) object;
//                            for (int i = 0; i < oldMapEntryes.size(); i++) {
//                                final com.dht.money.models.MapEntry mapEntry = oldMapEntryes.get(i);
//                                final MapEntrySorted mapEntrySorted = new MapEntrySorted(mapEntry.getStartByte(), mapEntry.getLength());
//                                mapEntrySorted.setId(i);
//                                mapEntries.add(mapEntrySorted);
//                            }
//                            saveIndex();
//                        }
//                    } else
//                        mapEntries.addAll((MapEntries) object);
//                }
                    final MapEntries mapEntryArrayList = (MapEntries) ObjectHelper.convertFromBytes(buf, null);
                    if (mapEntryArrayList != null)
                        mapEntries.addAll(mapEntryArrayList);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public int size() {
        return mapEntries.size();
    }

    @Override
    public boolean isEmpty() {
        return mapEntries.isEmpty();
    }

    @Override
    public boolean add(T t) {
        synchronized (this) {
            try {
                final long startByte;
                if (mapEntries.isEmpty())
                    startByte = 0;
                else {
                    final MapEntrySorted lastMapEntrySorted = mapEntries.get(mapEntries.size() - 1);
                    startByte = lastMapEntrySorted.getStartByte() + lastMapEntrySorted.getLength();
                }
                final byte[] bytes = ObjectHelper.convertToBytes((Serializable) t);
                cacheFile.seek(startByte);
                cacheFile.write(bytes);
                for (int i = 0; i < entryCaches.size(); i++) {
                    final EntryCache entryCache = entryCaches.get(i);
                    entryCache.setId(entryCache.getId() + 1);
                }
                entryCaches.add(new EntryCache(0, t));
                if (entryCaches.size() > bufferSize) entryCaches.remove(0);
                for (int i = 0; i < mapEntries.size(); i++) {
                    final MapEntrySorted mapEntrySorted = mapEntries.get(i);
                    mapEntrySorted.setId(mapEntrySorted.getId() + 1);
                }
                mapEntries.add(new MapEntrySorted(startByte, bytes.length));
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
            return true;
        }
    }

    public boolean addAllElements(@NonNull ArrayList<? extends T> c) {
        synchronized (this) {
            final int count = c.size();
            if (count == 0) return true;
            try {
                final byte[][] all = new byte[count][];
                for (int i = 0; i < count; i++)
                    all[i] = ObjectHelper.convertToBytes((Serializable) c.get(i));
                final long startByte;
                if (mapEntries.isEmpty())
                    startByte = 0;
                else {
                    final MapEntrySorted lastMapEntrySorted = mapEntries.get(mapEntries.size() - 1);
                    startByte = lastMapEntrySorted.getStartByte() + lastMapEntrySorted.getLength();
                }
                cacheFile.seek(startByte);
                for (int i = 0; i < count; i++)
                    cacheFile.write(all[i]);
                for (int u = 0; u < entryCaches.size(); u++) {
                    final EntryCache entryCache = entryCaches.get(u);
                    entryCache.setId(entryCache.getId() + count);
                }
                for (int u = 0; u < mapEntries.size(); u++) {
                    final MapEntrySorted mapEntrySorted = mapEntries.get(u);
                    mapEntrySorted.setId(mapEntrySorted.getId() + count);
                }
                long entryStart = startByte;
                for (int i = 0; i < count; i++) {
                    final int newId = count - 1 - i;
                    final MapEntrySorted mapEntrySorted = new MapEntrySorted(entryStart, all[i].length);
                    mapEntrySorted.setId(newId);
                    mapEntries.add(mapEntrySorted);
                    entryStart += all[i].length;
                    entryCaches.add(new EntryCache(newId, c.get(i)));
                    if (entryCaches.size() > bufferSize) entryCaches.remove(0);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }
        return true;
    }

    @Override
    public T get(int id) {
        synchronized (this) {
            final T object = entryCaches.search(id);
            if (object != null) return object;
            try {
                final MapEntrySorted mapEntrySorted = mapEntries.getById(id);
                if (mapEntrySorted != null) {
                    cacheFile.seek(mapEntrySorted.getStartByte());
                    final byte[] buf = new byte[mapEntrySorted.getLength()];
                    cacheFile.read(buf);
                    final T entry = (T) ObjectHelper.convertFromBytes(buf, null);
                    if (entry != null) {
                        entryCaches.add(new EntryCache(id, entry));
                        if (entryCaches.size() > bufferSize) entryCaches.remove(0);
                    } else {
                        for (int i = id; i < mapEntries.size(); i++) {
                            mapEntries.remove(i);
                            i--;
                        }
                        saveIndex();
                    }
                    return entry;
                } else {
                    for (int i = id; i < mapEntries.size(); i++) {
                        mapEntries.remove(i);
                        i--;
                    }
                    saveIndex();
                    return null;
                }
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }


    public ArrayList<T> subList(int fromId, int toId) {
        final ArrayList<T> result = new ArrayList<>();
        synchronized (this) {
            if (toId > mapEntries.size()) toId = mapEntries.size();
            if (fromId < 0) fromId = 0;
            for (int i = fromId; i < toId; i++) {
                final T object = entryCaches.search(i);
                if (object != null) {
                    result.add(object);
                    continue;
                }
                final MapEntrySorted mapEntrySorted = mapEntries.getById(i);
                if (mapEntrySorted == null) return result;
                try {
                    cacheFile.seek(mapEntrySorted.getStartByte());
                    final byte[] buf = new byte[mapEntrySorted.getLength()];
                    cacheFile.read(buf);
                    final T entry = (T) ObjectHelper.convertFromBytes(buf, null);
                    if (entry != null)
                        result.add(entry);
                    else return result;
                } catch (Exception e) {
                    e.printStackTrace();
                    return result;
                }
            }
        }
        return result;
    }

    @Override
    public boolean remove(Object element) {
        synchronized (this) {
            for (int i = 0; i < mapEntries.size(); i++) {
                final T elementLocal = get(i);
                if (element.equals(elementLocal)) {
                    remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public T remove(int id) {
        synchronized (this) {
            entryCaches.removeUntil(id);
            final MapEntrySorted mapEntrySorted = mapEntries.getById(id);
            if (mapEntrySorted == null) return null;
            final int index = mapEntries.indexOf(mapEntrySorted);
            mapEntries.remove(index);
            for (int i = 0; i < mapEntries.size(); i++) {
                final MapEntrySorted mapEntrySortedLocal = mapEntries.get(i);
                if (mapEntrySortedLocal.getId() > id)
                    mapEntrySortedLocal.setId(mapEntrySortedLocal.getId() - 1);
                if (i >= index)
                    mapEntrySortedLocal.setStartByte(mapEntrySortedLocal.getStartByte() - mapEntrySorted.getLength());
            }
            try {
                moveTail(mapEntrySorted.getStartByte() + mapEntrySorted.getLength(), mapEntrySorted.getStartByte());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private void moveTail(long from, long to) throws IOException {
        if (from == to) return;
        long tailLength = Math.max(0, cacheFile.length() - from);
        if (tailLength > 0) {
            final byte[] buf = new byte[(int) Math.min(Constants.FILE_BUFFER_LENGTH, tailLength)];
            if (to < from) {
                long remaining = tailLength;
                while (remaining > 0) {
                    final int n = (int) Math.min(buf.length, remaining);
                    final long offset = tailLength - remaining;
                    cacheFile.seek(from + offset);
                    if (cacheFile.read(buf, 0, n) != n)
                        throw new IOException("Unexpected end of data file");
                    cacheFile.seek(to + offset);
                    cacheFile.write(buf, 0, n);
                    remaining -= n;
                }
            } else {
                while (tailLength > 0) {
                    final int n = (int) Math.min(buf.length, tailLength);
                    final long offset = tailLength - n;
                    cacheFile.seek(from + offset);
                    if (cacheFile.read(buf, 0, n) != n)
                        throw new IOException("Unexpected end of data file");
                    cacheFile.seek(to + offset);
                    cacheFile.write(buf, 0, n);
                    tailLength -= n;
                }
            }
        }
        if (to < from) cacheFile.setLength(to + tailLength);
    }

    public boolean replaceElement(int id, T t) {
        synchronized (this) {
            final MapEntrySorted mapEntrySorted = mapEntries.getById(id);
            if (mapEntrySorted == null) return false;
            final int index = mapEntries.indexOf(mapEntrySorted);
            try {
                final byte[] bytes = ObjectHelper.convertToBytes((Serializable) t);
                final int oldLength = mapEntrySorted.getLength();
                moveTail(mapEntrySorted.getStartByte() + oldLength, mapEntrySorted.getStartByte() + bytes.length);
                cacheFile.seek(mapEntrySorted.getStartByte());
                cacheFile.write(bytes);
                mapEntrySorted.setLength(bytes.length);
                final long delta = bytes.length - oldLength;
                if (delta != 0) {
                    for (int i = index + 1; i < mapEntries.size(); i++) {
                        final MapEntrySorted mapEntrySortedLocal = mapEntries.get(i);
                        mapEntrySortedLocal.setStartByte(mapEntrySortedLocal.getStartByte() + delta);
                    }
                }
                entryCaches.replaceElement(id, t);
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
            return true;
        }
    }

    public void setFirst(int id) {
        final MapEntrySorted mapEntrySorted = mapEntries.getById(id);
        if (mapEntrySorted == null) return;
        for (int i = 0; i < mapEntries.size(); i++) {
            final MapEntrySorted mapEntrySortedLocal = mapEntries.get(i);
            if (mapEntrySortedLocal.getId() < id)
                mapEntrySortedLocal.setId(mapEntrySortedLocal.getId() + 1);
        }
        mapEntrySorted.setId(0);
        for (int i = 0; i < entryCaches.size(); i++) {
            final EntryCache entryCacheLocal = entryCaches.get(i);
            if (entryCacheLocal.getId() < id)
                entryCacheLocal.setId(entryCacheLocal.getId() + 1);
            else if (entryCacheLocal.getId() == id)
                entryCacheLocal.setId(0);
        }
    }

    public int getId(T element) {
        synchronized (this) {
            for (int i = 0; i < entryCaches.size(); i++) {
                final EntryCache entryCache = entryCaches.get(i);
                if (entryCache.getEntry().equals(element)) return entryCache.getId();
            }
            for (int i = 0; i < mapEntries.size(); i++) {
                final MapEntrySorted mapEntrySorted = mapEntries.get(i);
                try {
                    cacheFile.seek(mapEntrySorted.getStartByte());
                    final byte[] buf = new byte[mapEntrySorted.getLength()];
                    cacheFile.read(buf);
                    final T entry = (T) ObjectHelper.convertFromBytes(buf, null);
                    if (entry == null) break;
                    else if (element.equals(entry)) return mapEntrySorted.getId();
                } catch (Exception e) {
                    e.printStackTrace();
                    break;
                }
            }
            return -1;
        }
    }

    public void saveIndex() {
        synchronized (this) {
            try {
                final File tmp = new File(cacheIndexFilePath + ".tmp");
                try (RandomAccessFile out = new RandomAccessFile(tmp, "rw")) {
                    out.setLength(0);
                    out.write(ObjectHelper.convertToBytes(mapEntries));
                }
                if (!tmp.renameTo(new File(cacheIndexFilePath)))
                    throw new IOException("Cannot replace " + cacheIndexFilePath);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void clear() {
        synchronized (this) {
            mapEntries.clear();
            entryCaches.clear();
            try {
                cacheFile.setLength(0);
                final RandomAccessFile cacheIndexFile = new RandomAccessFile(cacheIndexFilePath, "rw");
                cacheIndexFile.setLength(0);
                cacheIndexFile.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void clearClose() {
        mapEntries.clear();
        entryCaches.clear();
        try {
            cacheFile.setLength(0);
            cacheFile.close();
            final RandomAccessFile cacheIndexFile = new RandomAccessFile(cacheIndexFilePath, "rw");
            cacheIndexFile.setLength(0);
            cacheIndexFile.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        synchronized (this) {
            entryCaches.clear();
            try {
                cacheFile.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            saveIndex();
        }
    }

    public void freeResourcesClose() {
        synchronized (this) {
            mapEntries.clear();
            entryCaches.clear();
            try {
                cacheFile.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public boolean isEmptyArrayList() {
        return super.isEmpty();
    }

    public int sizeArrayList() {
        return super.size();
    }

    public boolean addArrayList(T element) {
        return super.add(element);
    }

    public T getArrayList(int index) {
        return super.get(index);
    }

    private class EntryCaches extends ArrayList<EntryCache> {
        public T search(int id) {
            for (int i = size() - 1; i > -1; i--) {
                final EntryCache entryCache = get(i);
                if (id == entryCache.getId())
                    return entryCache.getEntry();
            }
            return null;
        }

        public void removeUntil(int id) {
            for (int i = size() - 1; i > -1; i--) {
                if (get(i).getId() >= id)
                    remove(i);
            }
        }

        public EntryCache getById(int id) {
            for (int i = size() - 1; i > -1; i--) {
                final EntryCache entryCache = get(i);
                if (id == entryCache.getId())
                    return entryCache;
            }
            return null;
        }

        public void replaceElement(int id, T t) {
            for (int i = size() - 1; i > -1; i--) {
                final EntryCache entryCache = get(i);
                if (entryCache.getId() == id) {
                    entryCache.setEntry(t);
                    return;
                }
            }
        }
    }

    private class EntryCache {
        private int id;
        private T entry;

        public EntryCache(int id, T entry) {
            this.id = id;
            this.entry = entry;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public T getEntry() {
            return entry;
        }

        public void setEntry(T entry) {
            this.entry = entry;
        }
    }

    private static class MapEntries extends ArrayList<MapEntrySorted> {
        private static final long serialVersionUID = 1;

        public MapEntrySorted getById(int id) {
            for (int i = size() - 1; i > -1; i--) {
                final MapEntrySorted mapEntrySorted = get(i);
                if (id == mapEntrySorted.getId())
                    return mapEntrySorted;
            }
            return null;
        }

        public MapEntrySorted removeById(int id) {
            for (int i = size() - 1; i > -1; i--) {
                final MapEntrySorted mapEntrySorted = get(i);
                if (id == mapEntrySorted.getId()) {
                    remove(i);
                    return mapEntrySorted;
                }
            }
            return null;
        }
    }
}