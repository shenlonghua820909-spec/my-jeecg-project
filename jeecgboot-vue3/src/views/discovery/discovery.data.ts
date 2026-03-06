import { BasicColumn, FormSchema } from '/@/components/Table';

export const searchFormSchema: FormSchema[] = [
  {
    field: 'keyword',
    label: '关键字',
    component: 'Input',
    colProps: { span: 8 },
    defaultValue: '红楼梦'
  }
];

export const columns: BasicColumn[] = [
  {
    title: '封面',
    dataIndex: 'cover',
    width: 80,
    align: 'center',
  },
  {
    title: '题名',
    dataIndex: 'computed_title',
    width: 300,
    align: 'left',
    customRender: ({ record }) => {
      let title = record.resource_ztm || '';
      
      if (record.resource_qttmxx) {
        title += ` : ${record.resource_qttmxx}`;
      }
      if (record.resource_ztbxcfjbs) {
        title += `. ${record.resource_ztbxcfjbs}`;
      }
      if (record.resource_ztbxcfjtm) {
        title += `, ${record.resource_ztbxcfjtm}`;
      }
      
      let parallelTitle = record.resource_blztm || '';
      if (record.resource_blqttmxx) {
        parallelTitle += ` : ${record.resource_blqttmxx}`;
      }
      
      if (parallelTitle) {
        title += `\n${parallelTitle}`;
      }
      
      return title;
    }
  },
  {
    title: '责任者',
    dataIndex: 'resource_zrz',
    width: 150,
  },
  {
    title: '责任方式',
    dataIndex: 'resource_zrfs',
    width: 100,
  },
  {
    title: 'ISBN',
    dataIndex: 'resource_isbn',
    width: 150,
  },
  {
    title: '出版社',
    dataIndex: 'resource_cbz',
    width: 150,
  },
  {
    title: '出版日期',
    dataIndex: 'resource_cbrq',
    width: 120,
  }
];
